package com.cosmicdeflation.cryptogenerator.entity;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.entity.converter.DecimalConverter;
import com.cosmicdeflation.cryptogenerator.entity.converter.JsonMapConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "EXCHANGE_ORDER")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", unique = true)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TRADING_STRATEGY_ID")
    private TradingStrategy tradingStrategy;

    @Enumerated(EnumType.STRING)
    @Column(name = "TYPE", nullable = false)
    private Order.Type type;

    @Enumerated(EnumType.STRING)
    @Column(name = "SIDE", nullable = false)
    private Order.Side side;

    @Column(name = "SIMULATION", nullable = false)
    private boolean simulation;

    @Enumerated(EnumType.STRING)
    @Column(name = "POSITION_SIDE")
    private Order.PositionSide positionSide;

    @Enumerated(EnumType.STRING)
    @Column(name = "MARKET", nullable = false)
    private Order.Market market;

    @Column(name = "BASE_ASSET", nullable = false)
    private String baseAsset;

    @Column(name = "QUOTE_ASSET", nullable = false)
    private String quoteAsset;

    @Enumerated(EnumType.STRING)
    @Column(name = "EXCHANGE", nullable = false)
    private Order.Exchange exchange;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false)
    private Order.Status status;

    @Column(name = "EXCHANGE_ORDER_ID", nullable = false)
    private String exchangeOrderId;

    @Column(name = "PRICE", nullable = false)
    @Convert(converter = DecimalConverter.class)
    private Decimal price;

    @Column(name = "ORIGINAL_QUANTITY", nullable = false)
    @Convert(converter = DecimalConverter.class)
    private Decimal originalQuantity;

    @Column(name = "EXECUTED_QUANTITY")
    @Convert(converter = DecimalConverter.class)
    private Decimal executedQuantity;

    //    @OneToOne(mappedBy = "closeOrder")
    //    private Trade trade;

    @Column(name = "FEE")
    @Convert(converter = DecimalConverter.class)
    private Decimal fee;

    @Column(name = "FEE_ASSET")
    private String feeAsset;

    @Column(name = "leverage", nullable = false)
    @Builder.Default
    private Integer leverage = 1;

    @Column(name = "time_of_creation", nullable = false)
    private Date timeOfCreation;

    @Column(name = "time_of_last_update", nullable = false)
    private Date timeOfLastUpdate;

    @Column(name = "ROW_DATE", nullable = false)
    private Date rowDate;

    @Column(name = "LAST_UPDATE", nullable = false)
    private Date lastUpdate;

    @Column(name = "ADDITIONAL_INFOS", columnDefinition = "json")
    @Convert(converter = JsonMapConverter.class)
    private Map<String, Object> additionalInfos;

    @PrePersist
    public void prePersist() {
        this.rowDate = this.lastUpdate = new Date();
    }

    @PreUpdate
    public void preUpdate() {
        this.lastUpdate = new Date();
    }

    public enum Exchange {
        BINANCE, HUOBI
    }

    public enum Type {
        LIMIT, MARKET
    }

    public enum Side {
        BUY, SELL
    }

    public enum PositionSide {
        SHORT, LONG
    }

    public enum Market {
        SPOT, USDT_M
    }

    public boolean hasBeenClosed() {
        return closeStatusList().contains(status);
    }

    //Stati ripresi direttamente da bianance a questo indirizzo
    //https://github.com/binance/binance-spot-api-docs/blob/master/rest-api.md#user-content-enum-definitions
    //sono eventualmente da cambiare/eliminare/aggiungere a seconda dell'exchange
    public enum Status {
        NEW, //The order has been accepted by the engine.
        PARTIALLY_FILLED, //A part of the order has been filled.
        FILLED, //The order has been completed.
        FILLED_BY_TPSL,
        FILLED_WITH_OPENED_POSITION,
        FILLED_WITH_TPSL_PENDING,
        CANCELED, //The order has been canceled by the user.
        PARTIALLY_CANCELED,
        PENDING_CANCEL, //Currently unused
        REJECTED, //The order was not accepted by the engine and not processed.
        EXPIRED, //The order was canceled according to the order type's rules (e.g. LIMIT FOK orders with no fill, LIMIT IOC or MARKET orders that partially fill),
        LIQUIDATED,
        PARTIALLY_LIQUIDATED

        //or by the exchange, (e.g. orders canceled during liquidation, orders canceled during maintenance)
    }

    static List<Status> LIQUIDATED_STATUS_LIST = Arrays.asList(Status.LIQUIDATED, Status.PARTIALLY_LIQUIDATED);

    static List<Status> FILLED_STATUS_LIST = Arrays.asList(Status.FILLED, Status.FILLED_BY_TPSL);

    public static List<Status> closeStatusList() {
        return Stream.concat(
                FILLED_STATUS_LIST.stream(),
                LIQUIDATED_STATUS_LIST.stream()
        ).toList();
    }

    public static List<Status> profitAndLossReadyStatusList() {
        return Stream.of(
                        FILLED_STATUS_LIST.stream(),
                        LIQUIDATED_STATUS_LIST.stream(),
                        Stream.of(
                                Status.PARTIALLY_FILLED,
                                Status.FILLED_WITH_OPENED_POSITION,
                                Status.FILLED_WITH_TPSL_PENDING
                        )
                ).flatMap(Function.identity())
                .map(s -> (Status) s)
                .toList();
    }

}
