package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.response.PnlSummaryDto;
import com.cosmicdeflation.cryptogenerator.dto.response.ProfitAndLossDto;
import com.cosmicdeflation.cryptogenerator.entity.IterationProfitAndLoss;
import com.cosmicdeflation.cryptogenerator.exception.ProfitAndLossException;

import java.util.Date;
import java.util.Optional;

public interface ProfitAndLossService {

    ProfitAndLossDto getProfitAndLoss(Integer strategyId, Date fromDate, Date toDate, String assetToConvert, Optional<IterationProfitAndLoss> lastIterationCalculated) throws ProfitAndLossException;

    PnlSummaryDto getPnlSummary(Integer strategyId, String convertToAsset) throws ProfitAndLossException;

}
