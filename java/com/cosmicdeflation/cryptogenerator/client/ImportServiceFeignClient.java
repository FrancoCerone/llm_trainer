package com.cosmicdeflation.cryptogenerator.client;

import com.cosmicdeflation.cryptogenerator.dto.ImportRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(
        name = "importServiceFeignClient",
        url = "${external.import-request.schema}://${external.import-request.host}:${external.import-request.port}"
)
public interface ImportServiceFeignClient {

    @PostMapping("/api/import-request")
    ImportRequestDto createImportRequest(@RequestBody ImportRequestDto importRequestDto);

    @GetMapping("/api/import-request")
    List<ImportRequestDto> searchImportRequests(
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate,
            @RequestParam(value = "baseAsset", required = false) String baseAsset,
            @RequestParam(value = "quoteAsset", required = false) String quoteAsset,
            @RequestParam(value = "exchange", required = false) String exchange,
            @RequestParam(value = "market", required = false) String market,
            @RequestParam(value = "intervalType", required = false) String intervalType
    );

    @GetMapping("/api/import-request/{id}")
    List<ImportRequestDto> getImportRequest(@PathVariable("id") Integer id);

    @DeleteMapping("/api/import-request/delete-all")
    void deleteAllDataImportRequest();
}
