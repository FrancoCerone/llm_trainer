package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.IterationProfitAndLossDto;
import com.cosmicdeflation.cryptogenerator.dto.PageableFilterDto;
import com.cosmicdeflation.cryptogenerator.dto.response.PnlSummaryDto;
import com.cosmicdeflation.cryptogenerator.entity.IterationProfitAndLoss;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.BadRequestException;
import com.cosmicdeflation.cryptogenerator.exception.ProfitAndLossException;
import com.cosmicdeflation.cryptogenerator.factory.PageableFilterFactory;
import com.cosmicdeflation.cryptogenerator.factory.ProfitAndLossFactory;
import com.cosmicdeflation.cryptogenerator.repository.IterationProfitAndLossRepository;
import com.cosmicdeflation.cryptogenerator.repository.StrategyIterationRepository;
import com.cosmicdeflation.cryptogenerator.service.ProfitAndLossPageableService;
import com.cosmicdeflation.cryptogenerator.service.ResourceAccessService;
import com.cosmicdeflation.cryptogenerator.service.TradingStrategyService;
import com.cosmicdeflation.cryptogenerator.specification.ProfitAndLossFilterCriteria;
import com.cosmicdeflation.cryptogenerator.specification.ProfitAndLossSpecification;
import com.cosmicdeflation.cryptogenerator.utils.IntervalUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Log4j2
@Service
public class ProfitAndLossRetrieveAndStoreServiceImpl implements ProfitAndLossPageableService {


    ProfitAndLossCalculatedAtRuntimeServiceImpl profitAndLossRuntimeService;

    ResourceAccessService resourceAccessService;

    IterationProfitAndLossRepository iterationProfitAndLossRepository;

    TradingStrategyService tradingStrategyService;

    StrategyIterationRepository strategyIterationRepository;

    public ProfitAndLossRetrieveAndStoreServiceImpl(
            ProfitAndLossCalculatedAtRuntimeServiceImpl profitAndLossCalculatedAtRuntimeServiceImpl,
            ResourceAccessService resourceAccessService,
            IterationProfitAndLossRepository iterationProfitAndLossRepository,
            TradingStrategyService tradingStrategyService,
            StrategyIterationRepository strategyIterationRepository
    ) {
        this.profitAndLossRuntimeService = profitAndLossCalculatedAtRuntimeServiceImpl;
        this.resourceAccessService = resourceAccessService;
        this.iterationProfitAndLossRepository = iterationProfitAndLossRepository;
        this.tradingStrategyService = tradingStrategyService;
        this.strategyIterationRepository = strategyIterationRepository;
    }

    private Date resolveValidEndDate(TradingStrategy strategy, Date toDate) {

        TradingStrategy.Status status = strategy.getStatus();

        switch (status) {

            case TO_RUN:
                return null;
            case ACTIVE:
            case PAUSED:
            case INTERRUPTED:
            case IN_ERROR:
                // Ultima iterazione (strategia viva o interrotta a metà)
                Optional<StrategyIteration> lastOpt = strategyIterationRepository.findTopByTradingStrategyOrderByIterationIndexDesc(strategy);
                if (lastOpt.isEmpty()) {
                    // strategia "viva" ma mai partita davvero
                    return null;
                }
                return lastOpt.get().getTimeOfIteration();
            case COMPLETED:
                // Strategia finita normalmente
                // Ritorna l'end date solo se è > della data richiesta dall'utente
                if (toDate.after(strategy.getEndDate())) {
                    return strategy.getEndDate();
                }
                return toDate;
            default:
                // fallback impossibile, ma sicuro
                return null;
        }
    }


    @Override
    public Page<IterationProfitAndLossDto> getProfitAndLoss(Integer strategyId, Date fromDate, Date toDateToFix, String pnlAsset, Pageable pageable) throws ProfitAndLossException {

        if (toDateToFix.compareTo(fromDate) < 0) {
            return Page.empty();
        }

        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(strategyId);

        Date resolvedEndDate = resolveValidEndDate(tradingStrategy, toDateToFix);

        if (resolvedEndDate == null) {
            return Page.empty();
        }
        if (fromDate.after(resolvedEndDate)) {
            // caso strano succene quanto è andata in errore
            // non ha terminato e il metodo resolveValidEndDate ha sostituito con
            // una endDate minore della fromDate passata in input
            // come fallBack mettiamo una form data togliendo  la dimensione della pagina
            fromDate = IntervalUtils.getBeforeTimeByInterval(resolvedEndDate, tradingStrategy.getIntervalType(), pageable.getPageSize());
        }


        // questo perchè se vienisse passata una pagina troppo grande,
        // la query con JPA restituirebbe 0 elementi
        // e per noi avere 0 elementi vuol dire che vanno importati e salvati
        // ma nel caso della pagina "fuori dal range" in realtà non dobbiamo ne importare e ne salvar
        pageable = checkAndDecoratePageableData(pageable, fromDate, resolvedEndDate, tradingStrategy.getIntervalType());

        if (pnlAsset != null && !pnlAsset.equals(tradingStrategy.getProfitAndLossCurrency())) {
            throw new BadRequestException("Per adesso non gestiamo questo caso, dobbiamo aggiungere nella tabella il pnlCurrecy");
        }

        ProfitAndLossFilterCriteria pnlFilterCriteria = ProfitAndLossFilterCriteria.builder()
                .iterationDateGreaterThanOrEqualsTo(fromDate)
                .iterationDateLessThan(IntervalUtils.addTime(resolvedEndDate, tradingStrategy.getIntervalType()))
                .tradingStrategyId(strategyId)
                .build();
        Specification<IterationProfitAndLoss> specification = ProfitAndLossSpecification.build(pnlFilterCriteria);

        Optional<IterationProfitAndLoss> lastIterationPnlOpt = iterationProfitAndLossRepository.findTopByTradingStrategyOrderByIterationDateDesc(tradingStrategy);
        // mi recupera l'ultima iterazione sul DB
        Optional<Date> maxImportedOpt = lastIterationPnlOpt.map(IterationProfitAndLoss::getIterationDate);

        Date maxIterationImported;
        if (maxImportedOpt.isPresent()) {
            maxIterationImported = maxImportedOpt.get();
        } else {
            // se sul Db non ce ne sono nemmeno una diciamo che max imported è
            // da fromDate togliendo il tempo di una iterazione
            maxIterationImported = IntervalUtils.removeTime(fromDate, tradingStrategy.getIntervalType());
        }
        // mi recupero la data di partenza di cui voglio le iterazioni
        PageableFilterDto pageableFilterDto = PageableFilterFactory.buildPageable(fromDate, resolvedEndDate, tradingStrategy.getIntervalType(), pageable);
        Date toDateFormPage = pageableFilterDto.getEndTime();

        Date toDateLessOne = IntervalUtils.removeTime(toDateFormPage, tradingStrategy.getIntervalType());
        // non usare l'equals perche se ti ritrovi un TimeStamp non funziona!
        if (maxIterationImported.after(toDateLessOne)) {
            return iterationProfitAndLossRepository.findAll(specification, pageable).map(ProfitAndLossFactory::create);
        } else {
            try {
                Optional<IterationProfitAndLoss> seedIterationOpt = lastIterationPnlOpt
                        .flatMap(lastImported -> iterationProfitAndLossRepository
                                .findTopByTradingStrategyAndIterationDateLessThanOrderByIterationDateDesc(
                                        tradingStrategy,
                                        lastImported.getIterationDate()
                                ));
                Date fromDateToCalculatePNL = lastIterationPnlOpt
                        .map(IterationProfitAndLoss::getIterationDate)
                        .orElse(fromDate);
                List<IterationProfitAndLossDto> iterationProfitAndLossDtos = profitAndLossRuntimeService
                        .getProfitAndLoss(strategyId, fromDateToCalculatePNL, pageableFilterDto.getEndTime(), pnlAsset, seedIterationOpt)
                        .getIterations();

                for (IterationProfitAndLossDto pnl : iterationProfitAndLossDtos) {
                    try {
                        IterationProfitAndLoss iteratoPnL = ProfitAndLossFactory.convert(pnl, tradingStrategy);
                        iterationProfitAndLossRepository.upsert(
                                iteratoPnL.getTradingStrategy().getId(),
                                iteratoPnL.getBaseAssetAmount().bigDecimalValue(),
                                iteratoPnL.getBaseFeeAmount().bigDecimalValue(),
                                iteratoPnL.getQuoteAssetAmount().bigDecimalValue(),
                                iteratoPnL.getQuoteFeeAmount().bigDecimalValue(),
                                iteratoPnL.getPnlAssetAmount().bigDecimalValue(),
                                iteratoPnL.getPnlAssetFeeAmount().bigDecimalValue(),
                                iteratoPnL.getIterationDate()
                        );
                    } catch (DataIntegrityViolationException ex) {
                        // → caso DUPLICATO: ignoro e smetto di salvare
                        if (ex.getCause() instanceof org.hibernate.exception.ConstraintViolationException) {
                            break; // smetto di salvare ulteriori iterazioni
                        }
                        throw ex; // altre D.I.V.E le rilancio
                    }
                }

                return iterationProfitAndLossRepository.findAll(specification, pageable)
                        .map(ProfitAndLossFactory::create);

            } catch (Exception e) {
                log.error("Error calculating P&L for strategy {}: {}", strategyId, e.getMessage());
                return Page.empty();
            }

        }
    }

    @Override
    public PnlSummaryDto getPnlSummary(Integer strategyId, String pnlAsset) throws ProfitAndLossException {
        // Ottieni tutti i dati PNL dalla strategia (senza limitazioni di date)
        TradingStrategy tradingStrategy = resourceAccessService.getTradingStrategy(strategyId);

        Page<IterationProfitAndLossDto> firstPnlDataPage = getFirstPnlPage(strategyId, tradingStrategy, pnlAsset);
        Page<IterationProfitAndLossDto> lastPnlDataPage = getLastPnlPage(strategyId, tradingStrategy, pnlAsset);


        // Caso: lista vuota - PNL = 0
        if (firstPnlDataPage.getContent().isEmpty() || lastPnlDataPage.getContent().isEmpty()) {
            return PnlSummaryDto.builder()
                    .pnlAsset(tradingStrategy.getProfitAndLossCurrency())
                    .initialPnlAssetAmount(Decimal.ZERO)
                    .finalPnlAssetAmount(Decimal.ZERO)
                    .finalPnlAssetFeeAmount(Decimal.ZERO)
                    .calculatedPnl(Decimal.ZERO)
                    .build();
        }


        // Recupera la prima e l'ultima iterazione
        IterationProfitAndLossDto firstIteration = firstPnlDataPage.getContent().get(0);
        IterationProfitAndLossDto lastIteration = lastPnlDataPage.getContent().get(0);

        Decimal firstPnlAssetAmount = firstIteration.getPnlAssetAmount();
        Decimal lastPnlAssetAmount = lastIteration.getPnlAssetAmount();
        Decimal lastPnlAssetFeeAmount = lastIteration.getPnlAssetFeeAmount();

        // Calcola il PNL: ultimo.pnlAssetAmount - primo.pnlAssetAmount - ultimo.pnlAssetFeeAmount
        Decimal calculatedPnl = lastPnlAssetAmount
                .subtract(firstPnlAssetAmount)
                .subtract(lastPnlAssetFeeAmount);

        return PnlSummaryDto.builder()
                .pnlAsset(tradingStrategy.getProfitAndLossCurrency())
                .initialPnlAssetAmount(firstPnlAssetAmount)
                .finalPnlAssetAmount(lastPnlAssetAmount)
                .finalPnlAssetFeeAmount(lastPnlAssetFeeAmount)
                .calculatedPnl(calculatedPnl)
                .build();
    }

    private Page<IterationProfitAndLossDto> getFirstPnlPage(Integer strategyId, TradingStrategy strategy, String pnlAsset) throws ProfitAndLossException {
        return getProfitAndLoss(
                strategyId,
                strategy.getStartDate(),
                strategy.getStartDate(),
                pnlAsset,
                PageRequest.of(0, 1)
        );
    }

    private Page<IterationProfitAndLossDto> getLastPnlPage(Integer strategyId, TradingStrategy strategy, String pnlAsset) throws ProfitAndLossException {
        Date maxDate = strategy.getEndDate();
        if (strategy.getStatus() != TradingStrategy.Status.COMPLETED) {
            Optional<StrategyIteration> lastIterationDone = strategyIterationRepository.findTopByTradingStrategyAndStatusEqualsOrderByIterationIndexDesc(strategy, StrategyIteration.IterationStatus.DONE);
            maxDate = lastIterationDone.isPresent() ? lastIterationDone.get().getTimeOfIteration() : strategy.getStartDate();
        }

        return getProfitAndLoss(
                strategyId,
                IntervalUtils.removeTime(maxDate, strategy.getIntervalType()),
                maxDate,
                pnlAsset,
                PageRequest.of(
                        0,
                        2,
                        Sort.by(Sort.Direction.DESC, "iterationDate")
                )
        );
    }

    private Pageable checkAndDecoratePageableData(Pageable pageable, Date fromDate, Date toDate, IntervalType intervalType) {

        long fromTime = fromDate.getTime();
        long toTime = toDate.getTime();
        long differenceTime = toTime - fromTime;
        Decimal difference = Decimal.valueOf(differenceTime);
        Decimal intervalTypeTime = Decimal.valueOf(intervalType.milliseconds());

        int maxNumberOfElement = difference.divide(intervalTypeTime).intValue();

        int pageSize = pageable.getPageSize();
        int pageNumber = pageable.getPageNumber();

        int totalElementPageable = pageSize + (pageSize * pageNumber);

        if ((totalElementPageable - pageSize) > maxNumberOfElement) {
            throw new BadRequestException("Requested page number is too large compared to available results.");
        }
        if (pageable.getSort().isUnsorted()) {
            pageable = PageRequest.of(
                    pageable.getPageNumber(),
                    pageable.getPageSize(),
                    Sort.by(Sort.Direction.ASC, "iterationDate")
            );
        }
        return pageable;

    }


}
