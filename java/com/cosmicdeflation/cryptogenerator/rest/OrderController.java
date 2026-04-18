package com.cosmicdeflation.cryptogenerator.rest;

import com.cosmicdeflation.cryptogenerator.dto.OrderDto;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateTPSLRequest;
import com.cosmicdeflation.cryptogenerator.exception.OrderException;
import com.cosmicdeflation.cryptogenerator.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
@Transactional
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public OrderDto newOrder(@RequestBody CreateNewOrder request) throws OrderException {
        return orderService.createOrder(request);
    }

    @GetMapping("/{id}")
    public OrderDto getOrder(@PathVariable Integer id) throws OrderException {
        return orderService.getOrder(id);
    }

    @PutMapping("/{id}/tpsl")
    public OrderDto createTPSL(@PathVariable Integer id, @RequestBody UpdateTPSLRequest request) throws OrderException {
        return orderService.createTPSL(id, request);
    }

    @DeleteMapping("/{id}/tpsl")
    public OrderDto cancelTPSL(@PathVariable Integer id) throws OrderException {
        return orderService.cancelTPSL(id);
    }
}

