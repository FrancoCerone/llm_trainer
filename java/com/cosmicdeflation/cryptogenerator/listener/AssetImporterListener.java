package com.cosmicdeflation.cryptogenerator.listener;

import com.cosmicdeflation.cryptogenerator.dto.ImportRequestDto;
import com.cosmicdeflation.cryptogenerator.service.CandlestickCacheLoaderService;
import com.cosmicdeflation.cryptogenerator.service.StrategyLauncherService;
import lombok.extern.log4j.Log4j2;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Log4j2
public class AssetImporterListener {

    @Autowired
    private CandlestickCacheLoaderService candlestickCacheLoaderService;

    @Autowired
    private StrategyLauncherService strategyLauncherService;

    /**
     * TODO: rimuovere quando si passerà a multi-istanza
     */
    private final Object lock = new Object();

    @RabbitListener(queues = "${rabbitmq.queue.candleStick-importer.name}")
    public void onMessage(ImportRequestDto dto) {
        synchronized (lock) {
            log.debug("Received import request: {}", dto);
            candlestickCacheLoaderService.load(dto);
            strategyLauncherService.launchIfReady(dto);
        }
    }
}
