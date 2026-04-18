package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.IterationProfitAndLossDto;
import com.cosmicdeflation.cryptogenerator.dto.response.PnlSummaryDto;
import com.cosmicdeflation.cryptogenerator.exception.ProfitAndLossException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;

public interface ProfitAndLossPageableService {
    Page<IterationProfitAndLossDto> getProfitAndLoss(Integer strategyId, Date fromDate, Date toDate, String assetToConvert, Pageable pageable) throws ProfitAndLossException;

    PnlSummaryDto getPnlSummary(Integer strategyId, String convertToAsset) throws ProfitAndLossException;
}
