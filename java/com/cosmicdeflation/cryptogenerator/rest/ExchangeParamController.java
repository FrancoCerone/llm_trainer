package com.cosmicdeflation.cryptogenerator.rest;

import com.cosmicdeflation.cryptogenerator.dto.CreateExchangeUserParamRequest;
import com.cosmicdeflation.cryptogenerator.dto.ExchangeParamDto;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateExchangeParamRequest;
import com.cosmicdeflation.cryptogenerator.service.ExchangeParamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exchange-param")
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ExchangeParamController {

    private final ExchangeParamService exchangeParamService;

    @PostMapping
    public ResponseEntity<ExchangeParamDto> createExchangeParam(
            @RequestBody CreateExchangeUserParamRequest request) {

        log.info("Creating exchange param for authenticated user");

        ExchangeParamDto createdParam = exchangeParamService.createExchangeParam(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdParam);
    }

    @GetMapping("/{paramId}")
    public ResponseEntity<ExchangeParamDto> getExchangeParam(
            @PathVariable Integer paramId) {

        log.info("Getting exchange param with id: {}", paramId);

        ExchangeParamDto param = exchangeParamService.getExchangeParam(paramId);
        return ResponseEntity.ok(param);
    }

    @GetMapping
    public ResponseEntity<List<ExchangeParamDto>> getAllExchangeParams() {

        log.info("Getting all exchange params for authenticated user");

        List<ExchangeParamDto> params = exchangeParamService.getAllExchangeParams();
        return ResponseEntity.ok(params);
    }

    @GetMapping("/pageable")
    public ResponseEntity<Page<ExchangeParamDto>> getExchangeParamsPageable(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Getting exchange params pageable for authenticated user");

        PageRequest pageable = PageRequest.of(page, size);
        Page<ExchangeParamDto> paramsPage = exchangeParamService.getExchangeParamsPageable(pageable);
        return ResponseEntity.ok(paramsPage);
    }

    @GetMapping("/exchange/{exchange}")
    public ResponseEntity<List<ExchangeParamDto>> getExchangeParamsByExchange(
            @PathVariable String exchange) {

        log.info("Getting exchange params for exchange: {}", exchange);

        List<ExchangeParamDto> params = exchangeParamService.getExchangeParamsByExchange(exchange);
        return ResponseEntity.ok(params);
    }

    @PutMapping("/{paramId}")
    public ResponseEntity<ExchangeParamDto> updateExchangeParam(
            @PathVariable Integer paramId,
            @RequestBody UpdateExchangeParamRequest request) {

        log.info("Updating exchange param with id: {}", paramId);

        ExchangeParamDto updatedParam = exchangeParamService.updateExchangeParam(paramId, request);
        return ResponseEntity.ok(updatedParam);
    }

    @DeleteMapping("/{paramId}")
    public ResponseEntity<Void> deleteExchangeParam(
            @PathVariable Integer paramId) {

        log.info("Deleting exchange param with id: {}", paramId);

        exchangeParamService.deleteExchangeParam(paramId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/exists")
    public ResponseEntity<Boolean> checkExchangeParamExists(
            @RequestParam String exchange,
            @RequestParam String key) {

        log.info("Checking if exchange param exists for exchange: {}, key: {}", exchange, key);

        boolean exists = exchangeParamService.existsByUserAndExchangeAndKey(exchange, key);
        return ResponseEntity.ok(exists);
    }

}
