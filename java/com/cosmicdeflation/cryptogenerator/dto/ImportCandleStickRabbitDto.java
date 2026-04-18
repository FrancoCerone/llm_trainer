package com.cosmicdeflation.cryptogenerator.dto;

import com.cosmicdeflation.cryptogenerator.dto.request.SymbolDto;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportCandleStickRabbitDto {

  Date startDate;
  Date endDate;
  Integer strategyId;
  String exchange;
  String market;
  String interval;
  SymbolDto importedSymbol;
  List<SymbolDto> symbolList;

}
