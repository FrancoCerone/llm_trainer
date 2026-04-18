package com.cosmicdeflation.cryptogenerator.exchange.impl;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateTPSLRequest;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.exchange.UsdtMarginApi;
import com.cosmicdeflation.cryptogenerator.factory.HuobiApiClientFactory;
import com.cosmicdeflation.cryptogenerator.factory.OrderFactory;
import com.cosmicdeflation.cryptogenerator.repository.OrderRepository;
import com.cosmicdeflation.cryptogenerator.service.AuthenticationService;
import com.cosmicdeflation.cryptogenerator.service.CandleStickService;
import com.cosmicdeflation.cryptogenerator.service.IterationService;
import com.cosmicdeflation.cryptogenerator.utils.HuobiConverterUtils;
import com.cosmicdeflation.cryptogenerator.utils.LiquidationUtil;
import com.huobi.api.exception.ApiException;
import com.huobi.api.request.trade.*;
import com.huobi.api.response.trade.*;
import com.huobi.api.service.trade.TradeAPIService;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

import static java.util.Objects.requireNonNull;

@Log4j2
@Service
@AllArgsConstructor
public class HuobiUsdtMarginApi implements UsdtMarginApi {


    public static final String TPSL_OPEN_ORDER_EXCHANGE_STRING_IDS = "tpSlOpenOrdersStringIds";

    public static final String CLOSE_TPLS_ORDER_STR_ID = "closeTpLsOrderStrId";

    private static final String TRADE_VOLUME_KEY = "tradeVolume";


    //allows a user to place an order that immediately fills
    // against the best available price of the opposite side (the "opponent") in the order book.
    // Any portion of the order that cannot be filled immediately is cancelled.
    public static String MARKET_TYPE = "opponent_ioc";
    private final CandleStickService candleStickService;

    private AuthenticationService authenticationService;

    private HuobiApiClientFactory huobiApiClientFactory;

    private OrderRepository orderRepository;

    private IterationService iterationService;


    @Override
    public OrderDto openPosition(CreateNewOrder request) {
        OrderDto orderDto = openOrClosePosition(request);
        return orderDto;
    }


    @Override
    public OrderDto getPositionStatus(OrderDto orderDto) throws ExchangeApiException {

        TradeAPIService tradeAPIService = huobiApiClientFactory.newMarginRestClient();
        String contractCode = HuobiConverterUtils.getContractCode(orderDto.getBaseAsset(), orderDto.getQuoteAsset());

        SwapOrderInfoRequest orderInfoRequest = SwapOrderInfoRequest.builder()
                .orderId(orderDto.getExchangeOrderId())
                .contractCode(contractCode)
                .build();

        OrderDto updatedOrderDto = orderDto;

        try {
            SwapOrderInfoResponse response = tradeAPIService.swapOrderInfoRequest(orderInfoRequest);
            updatedOrderDto = OrderFactory.create(
                    Exchange.HUOBI,
                    response,
                    Market.USDT_M,
                    authenticationService.getAuthenticatedUser()
            );
        } catch (ApiException e) {
            if (e.getMessage() != null && e.getMessage().contains("\"err_code\":1017")) {

                log.warn("Ordine non trovato tra quelli attivi, provo swap_order_detail. OrderId: {}", orderDto.getExchangeOrderId());

                SwapOrderDetailRequest detailRequest = SwapOrderDetailRequest.builder()
                        .orderId(Long.valueOf(orderDto.getExchangeOrderId()))
                        .contractCode(contractCode)
                        .build();

                SwapOrderDetailResponse detailResponse = tradeAPIService.swapOrderDetailRequest(detailRequest);

                if (detailResponse != null && detailResponse.getData() != null) {

                    Integer status = detailResponse.getData().getStatus();
                    OrderStatus mappedStatus;

                    switch (status) {
                        case 1:
                        case 2:
                        case 3:
                            mappedStatus = OrderStatus.NEW;
                            break;
                        case 4:
                            mappedStatus = OrderStatus.PARTIALLY_FILLED;
                            break;
                        case 5:
                            mappedStatus = OrderStatus.PARTIALLY_CANCELED;
                            break;
                        case 6:
                            mappedStatus = OrderStatus.LIQUIDATED;
                            break;
                        case 7:
                            mappedStatus = OrderStatus.CANCELED;
                            break;
                        case 11:
                            mappedStatus = OrderStatus.PENDING_CANCEL;
                            break;
                        default:
                            throw new ExchangeApiException("Unknown HTX order status: " + status);
                    }
                    updatedOrderDto.setStatus(mappedStatus);
                    if (mappedStatus.equals(OrderStatus.LIQUIDATED)) {
                        List<CandleStickDto> candleSticks = LiquidationUtil.getCandleForUpdateLiquidationOrTpSl(orderDto, iterationService, candleStickService);
                        updatedOrderDto = LiquidationUtil.updateLiquidationByMargin(updatedOrderDto, candleSticks, orderRepository);
                    }


                } else {
                    log.error("HTX getPositionStatus failed. OrderId: {}, Response: {}",
                            orderDto.getExchangeOrderId(), detailResponse);

                    throw new ExchangeApiException(
                            "Errore durante recupero stato ordine HTX. OrderId: " + orderDto.getExchangeOrderId());
                }

            } else {
                throw new ExchangeApiException(
                        "Errore HTX swapOrderInfo. OrderId: " + orderDto.getExchangeOrderId() + " " + e.getMessage());
            }
        }

        List<String> tpSlOnOrder = Optional.ofNullable((List<String>) orderDto.getAdditionalInfos()
                        .get(TPSL_OPEN_ORDER_EXCHANGE_STRING_IDS))
                .orElse(Collections.emptyList());


        if (!tpSlOnOrder.isEmpty()) {
            updatedOrderDto.getAdditionalInfos().put(TPSL_OPEN_ORDER_EXCHANGE_STRING_IDS, tpSlOnOrder);
            updatedOrderDto.setStatus(OrderStatus.FILLED_WITH_TPSL_PENDING);

            SwapTpslHisordersRequset historyRequest = SwapTpslHisordersRequset.builder()
                    .contractCode(contractCode)
                    .sortBy("update_time")
                    .status("0")
                    .createDate(90L)
                    .pageSize(10)
                    .build();

            SwapTpslHisordersResponse historyResponse = tradeAPIService.swapTpslHisordersResponse(historyRequest);

            List<SwapTpslHisordersResponse.DataBean> historyData = historyResponse.getData();

            if (historyData.isEmpty() || historyData.get(0).getOrders() == null) {
                log.warn("Nessun TPSL storico trovato per ordine {}", orderDto.getExchangeOrderId());
                return updatedOrderDto;
            }

            Optional<SwapTpslHisordersResponse.DataBean.OrdersBean> submittedOrderOpt =
                    historyData.get(0).getOrders().stream()
                            .filter(o -> Integer.valueOf(4).equals(o.getStatus()) &&
                                    tpSlOnOrder.contains(o.getOrderIdStr()))
                            .findFirst();

            if (submittedOrderOpt.isPresent()) {

                Order closedOrder = orderRepository.save(
                        OrderFactory.createCloseCloseOrder(orderDto, submittedOrderOpt.get())
                );

                updatedOrderDto.setStatus(OrderStatus.FILLED_BY_TPSL);
                updatedOrderDto.getAdditionalInfos()
                        .put(CLOSE_TPLS_ORDER_STR_ID, closedOrder.getExchangeOrderId());
            }

        }


        return updatedOrderDto;
    }


    @Override
    public OrderDto createTPSL(OrderDto orderDto, UpdateTPSLRequest request) throws ExchangeApiException {
        requireNonNull(orderDto, "Order cannot be null");
        requireNonNull(request, "CreateTPSLRequest cannot be null");

        Map<String, Object> additionalInfos = Optional.ofNullable(orderDto.getAdditionalInfos())
                .orElseThrow(() -> new ExchangeApiException(
                        "Cannot update TPSL: additionalInfos is null for orderDto " + orderDto));

        Object tradeVolumeObj = Optional.ofNullable(additionalInfos.get(TRADE_VOLUME_KEY))
                .orElseThrow(() -> new ExchangeApiException(
                        "Cannot update TPSL: invalid or missing 'tradeVolume' in additionalInfos for passed orderDto. Value: "
                                + additionalInfos.get(TRADE_VOLUME_KEY)));
        BigDecimal tradeVolumeBigDecimal = BigDecimal.ZERO;
        if (tradeVolumeObj instanceof Decimal) {
            tradeVolumeBigDecimal = ((Decimal) tradeVolumeObj).bigDecimalValue();
        } else if (tradeVolumeObj instanceof BigDecimal) {
            tradeVolumeBigDecimal = (BigDecimal) tradeVolumeObj;
        } else if (tradeVolumeObj instanceof Integer) {
            tradeVolumeBigDecimal = BigDecimal.valueOf((Integer) tradeVolumeObj);
        }


        BigDecimal tpPrice = Optional.ofNullable(request.getTakeProfitPrice())
                .map(Decimal::bigDecimalValue).orElse(null);
        BigDecimal slPrice = Optional.ofNullable(request.getStopLossPrice())
                .map(Decimal::bigDecimalValue).orElse(null);

        String contractCode = HuobiConverterUtils.getContractCode(orderDto.getBaseAsset(), orderDto.getQuoteAsset());

        SwapTpslOrderRequest tpslOrderRequest = SwapTpslOrderRequest.builder()
                .contractCode(contractCode)
                .direction(HuobiConverterUtils.mapDirectionForTPSL(orderDto.getPositionSide()))
                .volume(tradeVolumeBigDecimal.setScale(0, RoundingMode.HALF_EVEN))
                .tpTriggerPrice(tpPrice.setScale(2, RoundingMode.HALF_EVEN))
                .tpOrderPrice(tpPrice.setScale(2, RoundingMode.HALF_EVEN))
                .tpOrderPriceType("optimal_5")
                .slTriggerPrice(slPrice.setScale(2, RoundingMode.HALF_EVEN))
                .slOrderPrice(slPrice.setScale(2, RoundingMode.HALF_EVEN))
                .slOrderPriceType("optimal_5")
                .build();

        TradeAPIService tradeAPIService = huobiApiClientFactory.newMarginRestClient();
        SwapTpslOrderResponse response = tradeAPIService.swapTpslOrderResponse(tpslOrderRequest);


        if (response != null && "ok".equalsIgnoreCase(response.getStatus())) {
            orderDto.setStatus(OrderStatus.FILLED_WITH_TPSL_PENDING);
            List<SwapTpslOrderResponse.DataBean> data = response.getData();

            SwapTpslOrderResponse.DataBean firstData = Optional.ofNullable(data)
                    .filter(list -> !list.isEmpty())
                    .map(list -> list.get(0))
                    .orElseThrow(() -> new ExchangeApiException(
                            "HTX TPSL update failed: response data is empty for orderDto " + orderDto.getExchangeOrderId()));

            List<SwapTpslOrderResponse.DataBean.tpOrderBean> openTpOrders = Optional.ofNullable(firstData.getTpOrder())
                    .orElseGet(java.util.Collections::emptyList);
            List<SwapTpslOrderResponse.DataBean.slOrderBean> openSlOrders = Optional.ofNullable(firstData.getSlOrder())
                    .orElseGet(java.util.Collections::emptyList);


            List<String> tpIds = openTpOrders.stream().map(SwapTpslOrderResponse.DataBean.tpOrderBean::getOrderIdStr).toList();
            List<String> slIds = openSlOrders.stream().map(SwapTpslOrderResponse.DataBean.slOrderBean::getOrderIdStr).toList();

            List<String> allIds = new ArrayList<>();
            allIds.addAll(tpIds);
            allIds.addAll(slIds);
            additionalInfos.put(TPSL_OPEN_ORDER_EXCHANGE_STRING_IDS, allIds);

            return orderDto;
        }

        log.error("HTX TPSL update failed. OrderId: {}, Response: {}",
                orderDto.getExchangeOrderId(), response);

        throw new ExchangeApiException(
                "Errore durante aggiornamento TPSL su HTX: " +
                        (response != null ? response.getErrMag() : "Null response"));
    }

    @Override
    public OrderDto cancelTPSL(OrderDto orderDto) throws ExchangeApiException {
        requireNonNull(orderDto, "Order cannot be null");
        Map<String, Object> additionalInfos = Optional.ofNullable(orderDto.getAdditionalInfos())
                .orElseThrow(() -> new ExchangeApiException(
                        "Cannot cancel TPSL: additionalInfos is null for orderDto " + orderDto));
        Object idsObj = additionalInfos.get(TPSL_OPEN_ORDER_EXCHANGE_STRING_IDS);
        if (idsObj == null) {
            log.warn("No TPSL orders to cancel for order {}", orderDto.getExchangeOrderId());
            return orderDto;
        }
        List<String> orderIds;
        if (idsObj instanceof List<?>) {
            orderIds = ((List<?>) idsObj).stream()
                    .map(Object::toString)
                    .toList();
        } else {
            throw new ExchangeApiException(
                    "Invalid TPSL ids format in additionalInfos for order " + orderDto.getExchangeOrderId());
        }

        if (orderIds.isEmpty()) {
            log.warn("TPSL id list is empty for order {}", orderDto.getExchangeOrderId());
            return orderDto;
        }

        SwapTpslCancelRequest cancelRequest = SwapTpslCancelRequest.builder()
                .orderId(String.join(",", orderIds))
                .contractCode(HuobiConverterUtils.getContractCode(orderDto.getBaseAsset(), orderDto.getQuoteAsset()))
                .build();

        TradeAPIService tradeAPIService = huobiApiClientFactory.newMarginRestClient();

        SwapTpslCancelResponse response = tradeAPIService.swapTpslCancelResponse(cancelRequest);

        if (response != null && "ok".equalsIgnoreCase(response.getStatus())) {

            log.info("HTX TPSL cancelled successfully. OrderId: {}, TPSL IDs: {}",
                    orderDto.getExchangeOrderId(), orderIds);

            additionalInfos.remove(TPSL_OPEN_ORDER_EXCHANGE_STRING_IDS);

            orderDto.setStatus(OrderStatus.FILLED);

            return orderDto;
        }

        log.error("HTX TPSL cancel failed. OrderId: {}, Response: {}",
                orderDto.getExchangeOrderId(), response);

        throw new ExchangeApiException(
                "Errore durante cancellazione TPSL su HTX: " +
                        (response != null ? response.toString() : "Null response"));
    }

    // TODO: un volta che si implemetna la chiata vera e non cablata, AGGIUNGERE CACHE!!
    @Override
    public Decimal getTradingFeeRate(String baseAsset, String quoteAsset, OrderType orderType) {
//        AccountAPIService accountAPIService = huobiApiClientFactory.newAccountRestApi();
//        String contractCode = HuobiConverterUtils.getContractCode(baseAsset, quoteAsset);
//        SwapFeeResponse swapFeeResponse = accountAPIService.getSwapFeeResponse("", "", "", "", "");
//        SwapFeeResponse.DataBean dataWithFee = swapFeeResponse.getData().stream()
//                .filter(dataBean -> dataBean.getContractCode().equals(contractCode))
//                .findFirst()
//                .orElseThrow(() -> new IllegalArgumentException("Fee not found for contract code = " + contractCode));
//        String stringfee = orderType.equals(OrderType.LIMIT) ? dataWithFee.getCloseMakerFee() : dataWithFee.getCloseTakerFee();

        // TODO: aggiungere anche la differenziazione del tipo di ordine, se BUY o SELLs
        // attualmente nella responce sono uguali ma in futuro potrebbero cambiare
        //        {
        //            "symbol": "STG",
        //                "contract_code": "STG-USDT",
        //                "open_maker_fee": "0.0002",
        //                "open_taker_fee": "0.0005",
        //                "close_maker_fee": "0.0002",
        //                "close_taker_fee": "0.0005",
        //                "fee_asset": "USDT",
        //                "delivery_fee": "0",
        //                "business_type": "swap",
        //                "contract_type": "swap",
        //                "pair": "STG-USDT",
        //                "trade_partition": "USDT"
        //        },
        String stringfee = "0.0005";//orderType.equals(OrderType.LIMIT) ? dataWithFee.getCloseMakerFee() : dataWithFee.getCloseTakerFee();
        return Decimal.valueOf(stringfee);
    }

    @Override
    public OrderDto closePosition(CreateNewOrder closeOrder) {
        return openOrClosePosition(closeOrder);

    }


    private OrderDto openOrClosePosition(CreateNewOrder request) {
        TradeAPIService tradeAPIService = huobiApiClientFactory.newMarginRestClient();
        SwapOrderRequest swapOrderRequest = SwapOrderRequest.builder()
                .volume(HuobiConverterUtils.getVolume(request))
                // TODO: impostare il clientOrderId
                .contractCode(HuobiConverterUtils.getContractCode(request))
                .offset(HuobiConverterUtils.getOffset(request))
                .direction(HuobiConverterUtils.getDirection(request))
                .orderPriceType(MARKET_TYPE)
                .leverRate(request.getLeverRate())
                .build();
        // Craete the new Order
        SwapOrderResponse swapOrderResponse = tradeAPIService.swapOrderRequest(swapOrderRequest);
        // Get Info with another api!
        SwapOrderInfoRequest newOrderRequest = SwapOrderInfoRequest
                .builder()
                .orderId(swapOrderResponse.getData().getOrderIdStr())
                .contractCode(HuobiConverterUtils.getContractCode(request))
                .build();
        SwapOrderInfoResponse swapOrderInfoResponse = tradeAPIService.swapOrderInfoRequest(newOrderRequest);


        OrderDto orderDto = OrderFactory.create(Exchange.HUOBI, swapOrderInfoResponse, Market.USDT_M, authenticationService.getAuthenticatedUser());

        if (orderDto.getType() == OrderType.MARKET && orderDto.getSide() == OrderSide.BUY) {
            // Per adesso facciamo che l'ordine a MARKET lo consideriamo FILLATO
            //  TODO: valutare una implementazione più precisa
            orderDto.setStatus(OrderStatus.FILLED_WITH_OPENED_POSITION);
        }

        return orderDto;
    }

    @Override
    public Exchange getType() {
        return Exchange.HUOBI;
    }


}

