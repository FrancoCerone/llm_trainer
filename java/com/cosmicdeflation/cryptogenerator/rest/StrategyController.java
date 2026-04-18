package com.cosmicdeflation.cryptogenerator.rest;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateStrategyRequest;
import com.cosmicdeflation.cryptogenerator.dto.response.PnlSummaryDto;
import com.cosmicdeflation.cryptogenerator.dto.response.ProfitAndLossDto;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.ProfitAndLossException;
import com.cosmicdeflation.cryptogenerator.rest.deserialized.DateDeserializer;
import com.cosmicdeflation.cryptogenerator.service.TradingStrategyService;
import com.cosmicdeflation.cryptogenerator.service.impl.ProfitAndLossCalculatedAtRuntimeServiceImpl;
import com.cosmicdeflation.cryptogenerator.service.impl.ProfitAndLossRetrieveAndStoreServiceImpl;
import com.cosmicdeflation.cryptogenerator.specification.TradingStrategyFilterCriteria;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Optional;

import static java.util.Objects.nonNull;

@RestController
@RequestMapping("/api/strategy")
@RequiredArgsConstructor
@Transactional
public class StrategyController {

    private final TradingStrategyService tradingStrategyService;
    private final ProfitAndLossRetrieveAndStoreServiceImpl pnlRetrieveAndStoreService;

    private final ProfitAndLossCalculatedAtRuntimeServiceImpl pnlCalculateRuntimeService;

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStrategy(
            @PathVariable Integer id,
            @RequestParam(value = "force", defaultValue = "false") boolean force) {
        try {
            tradingStrategyService.deleteStrategy(id, force); // Invochiamo il metodo dal servizio
            return ResponseEntity.noContent().build(); // Restituiamo un 204 se tutto ok
        } catch (Exception ex) {
            // L'eccezione custom sarà gestita separatamente dal RestControllerAdvice
            throw ex;
        }
    }

    @DeleteMapping(value = "/{id}/iterations")
    public Integer deleteIterationData(@PathVariable Integer id) {
        return tradingStrategyService.deleteIterationData(id);
    }

    @PostMapping(value = "/")
    public Integer createStrategy(@RequestBody CreateStrategyRequest request) {
        return tradingStrategyService.createTradingStrategy(request).getId();
    }

    @GetMapping(value = "/{id}")
    public TradingStrategyDto getStrategy(@PathVariable Integer id) {
        return tradingStrategyService.get(id);
    }

    @GetMapping(value = "/")
    public Page<TradingStrategyDto> getStrategies(
            @RequestParam(required = false) StrategyStatus status,
            @RequestParam(required = false) Market market,
            @RequestParam(required = false) Exchange exchange,
            @RequestParam(required = false) String baseAsset,
            @RequestParam(required = false) String quoteAsset,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {

        TradingStrategyFilterCriteria filterCriteria = TradingStrategyFilterCriteria.builder()
                .status(nonNull(status) ? TradingStrategy.Status.valueOf(status.name()) : null)
                .market(nonNull(market) ? market.name() : null)
                .exchange(nonNull(exchange) ? exchange.name() : null)
                .baseAsset(baseAsset)
                .quoteAsset(quoteAsset)
                .build();

        Sort sort;
        if (sortBy == null || sortBy.isBlank()) {
            // default: id ASC
            sort = Sort.by("id").descending();
        } else {
            sort = sortDir.equalsIgnoreCase("desc")
                    ? Sort.by(sortBy).descending()
                    : Sort.by(sortBy).ascending();
        }

        PageRequest pageable = PageRequest.of(page, size, sort);
        return tradingStrategyService.getStrategiesForAuthenticatedUser(filterCriteria, pageable);
    }

    @PatchMapping(value = "/{id}")
    public TradingStrategyDto update(@PathVariable Integer id, @RequestBody UpdateStrategyRequest request) {
        return tradingStrategyService.update(id, request);
    }

    @GetMapping(value = "/{id}/pnl")
    public ProfitAndLossDto getProfitAndLoss(
            @PathVariable Integer id,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String convertToAsset
    ) throws ProfitAndLossException {
        Date fromDate = nonNull(from) ? DateDeserializer.parseFromString(from) : null;
        Date toDate = nonNull(to) ? DateDeserializer.parseFromString(to) : null;
        return pnlCalculateRuntimeService.getProfitAndLoss(id, fromDate, toDate, convertToAsset, Optional.empty());
    }

    @GetMapping(value = "/{id}/pnl-pageable")
    public Page<IterationProfitAndLossDto> getPageableProfitAndLoss(
            @PathVariable Integer id,
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam(required = false) String convertToAsset,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) throws ProfitAndLossException {
        Date fromDate = nonNull(from) ? DateDeserializer.parseFromString(from) : null;
        Date toDate = nonNull(to) ? DateDeserializer.parseFromString(to) : null;
        PageRequest pageable = PageRequest.of(page, size);
        return pnlRetrieveAndStoreService.getProfitAndLoss(id, fromDate, toDate, convertToAsset, pageable);
    }

    @GetMapping(value = "/{id}/pnl-summary")
    public PnlSummaryDto getPnlSummary(
            @PathVariable Integer id,
            @RequestParam(required = false) String convertToAsset
    ) throws ProfitAndLossException {
        return pnlRetrieveAndStoreService.getPnlSummary(id, convertToAsset);
    }
}
