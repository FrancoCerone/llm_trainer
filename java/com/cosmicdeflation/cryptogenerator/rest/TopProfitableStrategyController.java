package com.cosmicdeflation.cryptogenerator.rest;

import com.cosmicdeflation.cryptogenerator.dto.StrategyType;
import com.cosmicdeflation.cryptogenerator.dto.response.TopProfitableStrategyDto;
import com.cosmicdeflation.cryptogenerator.service.impl.TopProfitableStrategyServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/top-profitable-strategies")
@RequiredArgsConstructor
public class TopProfitableStrategyController {

    private final TopProfitableStrategyServiceImpl topProfitableStrategyService;

    @GetMapping
    @Transactional(readOnly = true)
    public List<TopProfitableStrategyDto> getTopProfitableStrategies(
            @RequestParam(required = false) StrategyType type,
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        return topProfitableStrategyService.getTopProfitableStrategies(type, limit);
    }
}
