package com.cosmicdeflation.cryptogenerator.rest;

import com.cosmicdeflation.cryptogenerator.dto.IterationDto;
import com.cosmicdeflation.cryptogenerator.dto.StrategyIterationDto;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateIterationRequest;
import com.cosmicdeflation.cryptogenerator.dto.request.QueueIterationRequest;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.IterationException;
import com.cosmicdeflation.cryptogenerator.factory.StrategyIterationFactory;
import com.cosmicdeflation.cryptogenerator.service.IterationService;
import com.cosmicdeflation.cryptogenerator.service.ResourceAccessService;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Optional;

@RestController
@RequestMapping("/api/iteration")
@RequiredArgsConstructor
@Transactional
public class IterationController {

    private final AmqpTemplate oneMinuteIterationQueueClient;
    private final IterationService iterationService;
    private final ResourceAccessService resourceAccessService;

    @PostMapping("/queue")
    public void queueIteration(@RequestBody QueueIterationRequest request) {
        IterationDto iteration = IterationDto.builder()
                .strategyId(request.getId())
                .build();
        oneMinuteIterationQueueClient.convertAndSend(iteration);
    }

    @GetMapping("/strategy/{strategyId}/next-date")
    public ResponseEntity<String> getDateOfNextIteration(@PathVariable Integer strategyId) {
        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(strategyId);
        Date nextIterationDate = iterationService.getDateOfNextIteration(tradingStrategy);
        return ResponseEntity.ok(DateUtils.convertDateToString(nextIterationDate));
    }

    @GetMapping("/strategy/{strategyId}/last-done")
    public ResponseEntity<StrategyIterationDto> getLastIterationDone(@PathVariable Integer strategyId) {
        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(strategyId);
        Optional<StrategyIteration> lastIterationDone = iterationService.getLastIterationDone(tradingStrategy);

        return lastIterationDone
                .map(iteration -> ResponseEntity.ok(StrategyIterationFactory.create(iteration)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/strategy/{strategyId}/is-first")
    public ResponseEntity<Boolean> isFirstIteration(@PathVariable Integer strategyId) {
        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(strategyId);
        boolean isFirst = iterationService.isFirstIteration(tradingStrategy);
        return ResponseEntity.ok(isFirst);
    }

    @PostMapping("/")
    public ResponseEntity<StrategyIterationDto> saveIteration(@RequestBody StrategyIterationDto iterationDto) throws IterationException {
        // Verifico l'accesso alla strategia
        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(iterationDto.getStrategyId());

        // Costruisco l'entità StrategyIteration
        StrategyIteration strategyIteration = StrategyIteration.builder()
                .id(iterationDto.getId())
                .iterationIndex(iterationDto.getIterationIndex())
                .tradingStrategy(tradingStrategy)
                .status(iterationDto.getStatus())
                .timeOfIteration(iterationDto.getTimeOfIteration())
                .executionTime(iterationDto.getExecutionTime())
                .build();

        StrategyIteration savedIteration = iterationService.save(strategyIteration);
        return ResponseEntity.ok(StrategyIterationFactory.create(savedIteration));
    }

    @GetMapping("/strategy/{strategyId}/last")
    public ResponseEntity<StrategyIterationDto> getLastIteration(@PathVariable Integer strategyId) {
        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(strategyId);
        Optional<StrategyIteration> lastIteration = iterationService.getLastIteration(tradingStrategy);

        return lastIteration
                .map(iteration -> ResponseEntity.ok(StrategyIterationFactory.create(iteration)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/create")
    public ResponseEntity<StrategyIterationDto> createNewIterationByDate(@RequestBody CreateIterationRequest request) throws IterationException {
        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(request.getStrategyId());

        StrategyIteration newIteration = iterationService.createNewIterationByDate(
                tradingStrategy,
                request.getTimeOfIteration(),
                request.getStatus()
        );

        return ResponseEntity.ok(StrategyIterationFactory.create(newIteration));
    }

    @GetMapping("/strategy/{strategyId}/last-date")
    public ResponseEntity<String> getLastIterationDate(@PathVariable Integer strategyId) {
        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(strategyId);
        Date lastIterationDate = iterationService.getLastIterationDate(tradingStrategy);
        return ResponseEntity.ok(DateUtils.convertDateToString(lastIterationDate));
    }

    @DeleteMapping("/strategy/{strategyId}")
    public ResponseEntity<Integer> deleteAllByStrategy(@PathVariable Integer strategyId) {
        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(strategyId);
        Integer deletedCount = iterationService.deleteAllByStrategy(tradingStrategy);
        return ResponseEntity.ok(deletedCount);
    }

    @DeleteMapping("/strategy/{strategyId}/except-last")
    public ResponseEntity<Void> deleteAllExceptLastByStrategy(@PathVariable Integer strategyId) {
        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(strategyId);
        Optional<StrategyIteration> lastIteration = iterationService.getLastIteration(tradingStrategy);

        if (lastIteration.isPresent()) {
            iterationService.deleteAllExceptLastByStrategy(tradingStrategy, lastIteration.get());
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    @GetMapping("/strategy/{strategyId}/pageable")
    public Page<StrategyIterationDto> getIterationsByStrategyPageable(
            @PathVariable Integer strategyId,
            @PageableDefault(page = 0, size = 10, sort = "timeOfIteration", direction = Sort.Direction.DESC) Pageable pageable) {
        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(strategyId);
        Page<StrategyIteration> iterationsPage = iterationService.getIterationsByStrategy(tradingStrategy, pageable);
        return iterationsPage.map(StrategyIterationFactory::create);
    }

    /**
     * Get all iterations with IN_ERROR status for a specific strategy, paginated
     */
    @GetMapping("/strategy/{strategyId}/errors")
    public Page<StrategyIterationDto> getIterationsInErrorByStrategy(
            @PathVariable Integer strategyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(strategyId);
        PageRequest pageable = PageRequest.of(page, size);
        Page<StrategyIteration> iterationsPage = iterationService.getIterationsInErrorByStrategy(tradingStrategy, pageable);
        return iterationsPage.map(StrategyIterationFactory::create);
    }
}
