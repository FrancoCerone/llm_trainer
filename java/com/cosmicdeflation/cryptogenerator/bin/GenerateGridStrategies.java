package com.cosmicdeflation.cryptogenerator.bin;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.strategy.param.grid.GridType;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

class Scratch {

    public static void main(String[] args) {

        try {
/*

Ci sono 4 tipi di variabili per una grid strategy

i (interval type = L'intervalo della strategia (esempio 1 ora, oppure 1 giorno)
tr (time range) = L'ampiezza dell'arco temporale della simulazione (esempio dal 01/01/2023 al 01/02/2023)
pr (price  range) = L'ampiezza del range del prezzo (esempio da 0.00025 a 0.001)
gn (grid numbers) = Il numero di griglie e di conseguenza l'ampiezza della griglia)

Proviamo a tenere ferme el seguenti variabili
i = 1h (intervallo orario)
tr = 03/09/2020 - 04/09/2020 (quindi singolo giorno)
pr = lo metterei infunzione del prezzo minimo e il prezzo massimo rispetto a tr, quindi min(price(tr) e max(price(tr))
gn = lo incrementiamo da 2 fino a che l'ampiezza della griglia è maggiore del transato comrpesa la fee (0,1%)
 */

            String baseAsset = "EGLD";
            String quoteAsset = "BTC";
            Exchange exchange = Exchange.BINANCE;
            IntervalType[] intervalTypes = new IntervalType[]{IntervalType.HOURLY};
            Date startDate = DateUtils.convertStringToDate("2020-09-04 00:00:00  UTC");
            Date endDate = DateUtils.addDays(startDate, 1);
            int gridNumbers = 100;

            for (IntervalType intervalType : intervalTypes) {
                for (int gridNumber = 2; gridNumber < gridNumbers; gridNumber++) {

                    Decimal baseAssetAmount = Decimal.valueOf(20.00D);
                    Decimal quoteAssetAmount = Decimal.valueOf(0.1936D);

                    Response getCandleStickResponse = getCandleStick(startDate, endDate, baseAsset, quoteAsset, exchange, intervalType);

                    String getCandleStickResponseBody = getBodyAsString(getCandleStickResponse);

                    RestResponsePage<CandleStickDto> candleSticks = unmarshall(getCandleStickResponseBody, new TypeReference<RestResponsePage<CandleStickDto>>() {
                    });

                    CandleStickDto minPriceCandleStick = candleSticks.stream()
                            .min(Comparator.comparing(CandleStickDto::getLow))
                            .orElseThrow(RuntimeException::new);
                    Decimal minPrice = minPriceCandleStick.getLow();
                    CandleStickDto maxPriceCandleStick = candleSticks.stream()
                            .max(Comparator.comparing(CandleStickDto::getHigh))
                            .orElseThrow(RuntimeException::new);
                    Decimal maxPrice = maxPriceCandleStick.getHigh();

                    String strategyName = String.format("%s - %s:%s", minPrice.toPlainString(), maxPrice.toPlainString(), gridNumber);
                    HashMap<String, Object> params = new HashMap<>();
                    params.put("GRID_TYPE", GridType.ARITHMETIC);
                    params.put("LOWER_PRICE", minPrice);
                    params.put("UPPER_PRICE", maxPrice);
                    params.put("NUMBER_OF_GRIDS", gridNumber);

                    CreateStrategyRequest request = CreateStrategyRequest.builder()
                            .name(strategyName)
                            .type(StrategyType.GRID)
                            .baseAsset(baseAsset)
                            .baseAssetAmount(baseAssetAmount)
                            .quoteAsset(quoteAsset)
                            .quoteAssetAmount(quoteAssetAmount)
                            .exchange(exchange)
                            .startDate(startDate)
                            .endDate(endDate)
                            .intervalType(intervalType)
                            .simulation(true)
                            .preserveIterationData(true)
                            .params(params)
                            .build();

                    Response createGridStrategyResponse = createGridStrategyRequest(request);
                    String createGridStrategyResponseBody = getBodyAsString(createGridStrategyResponse);
                    System.out.println("Strategy created with name " + strategyName + " and id " + createGridStrategyResponseBody);


                } //fine for gridNumbers

                wait(10);
            } //fine for IntervalTypes
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }

    }

    private static void wait(int seconds) {
        try {
            TimeUnit.SECONDS.sleep(seconds);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }


    private static Response createGridStrategyRequest(CreateStrategyRequest createStrategyRequest) {
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        MediaType mediaType = MediaType.parse("application/json");
        ObjectMapper objectMapper = new ObjectMapper();
        String bodyContent = null;
        try {
            bodyContent = objectMapper.writeValueAsString(createStrategyRequest);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        System.out.println("Request\n" + bodyContent);
        RequestBody body = RequestBody.create(mediaType, bodyContent);
        Request request = new Request.Builder()
                .url("http://localhost:8090/api/strategy/grid")
                .method("POST", body)
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Basic Um9iZXJ0b0JhbGR1Y2NpOnBhc3N3b3Jk")
                .build();
        try {
            return client.newCall(request).execute();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static Response getCandleStick(
            Date startDate,
            Date endDate,
            String baseAsset,
            String quoteAsset,
            Exchange exchange,
            IntervalType interval
    ) {
        OkHttpClient client = new OkHttpClient().newBuilder().build();

        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss z");

        String url = String.format(
                "http://localhost:8090/api/candleStick?startDate=%s&endDate=%s&baseAsset=%s&quoteAsset=%s&exchange=%s&intervalType=%s&page=0&size=100",
                dateFormat.format(startDate),
                dateFormat.format(endDate),
                baseAsset,
                quoteAsset,
                exchange.name(),
                interval.name()
        );
        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Basic Um9iZXJ0b0JhbGR1Y2NpOnBhc3N3b3Jk")
                .addHeader("Cookie", "JSESSIONID=93475A56242AE82D2F1260C7EDF6E685")
                .build();

        try {
            return client.newCall(request).execute();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static String getBodyAsString(Response response) {
        if (!response.isSuccessful()) {
            try {
                String errorResponseBody = response.body().string();
                String exceptionMessage = String.format("%s %s", response.code(), errorResponseBody);
                throw new RuntimeException(exceptionMessage);
            } catch (IOException e) {
                throw new RuntimeException(e.getMessage());
            }
        }

        try {
            return response.body().string();
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    private static <T> T unmarshall(String json, TypeReference<T> typeReference) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}


class RestResponsePage<T> extends PageImpl<T> {

    private static final long serialVersionUID = 3248189030448292002L;

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public RestResponsePage(
            @JsonProperty("content") List<T> content,
            @JsonProperty("number") int number,
            @JsonProperty("size") int size,
            @JsonProperty("totalElements") Long totalElements,
            @JsonProperty("pageable") JsonNode pageable,
            @JsonProperty("last") boolean last,
            @JsonProperty("totalPages") int totalPages,
            @JsonProperty("sort") JsonNode sort,
            @JsonProperty("first") boolean first,
            @JsonProperty("numberOfElements") int numberOfElements,
            @JsonProperty("empty") boolean empty
    ) {
        super(content, PageRequest.of(number, size), totalElements);
    }

    public RestResponsePage(List<T> content, Pageable pageable, long total) {
        super(content, pageable, total);
    }

    public RestResponsePage(List<T> content) {
        super(content);
    }

    public RestResponsePage() {
        super(new ArrayList<T>());
    }
}
