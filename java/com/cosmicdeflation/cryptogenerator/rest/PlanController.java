package com.cosmicdeflation.cryptogenerator.rest;

import com.cosmicdeflation.cryptogenerator.dto.PlanDto;
import com.cosmicdeflation.cryptogenerator.entity.Plan;
import com.cosmicdeflation.cryptogenerator.factory.PlanFactory;
import com.cosmicdeflation.cryptogenerator.repository.PlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
@Slf4j
public class PlanController {

    private final PlanRepository planRepository;

    @GetMapping
    public ResponseEntity<List<PlanDto>> getAllPlans() {
        log.info("Getting all plans");

        Iterable<Plan> all = planRepository.findAll();

        // Converte Iterable in Stream
        List<PlanDto> plans = StreamSupport.stream(all.spliterator(), false)
                .map(PlanFactory::create)
                .collect(Collectors.toList());

        return ResponseEntity.ok(plans);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlanDto> getPlanById(@PathVariable Integer id) {
        log.info("Getting plan with id: {}", id);

        Plan plan = planRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan not found with id: " + id));

        return ResponseEntity.ok(PlanFactory.create(plan));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<PlanDto> getPlanByName(@PathVariable String name) {
        log.info("Getting plan with name: {}", name);

        Plan plan = planRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Plan not found with name: " + name));

        return ResponseEntity.ok(PlanFactory.create(plan));
    }
}

