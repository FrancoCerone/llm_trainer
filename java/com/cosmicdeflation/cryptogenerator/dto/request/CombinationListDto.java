package com.cosmicdeflation.cryptogenerator.dto.request;

import com.cosmicdeflation.cryptogenerator.dto.CombinationElementDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@EqualsAndHashCode
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CombinationListDto {

  List<CombinationElementDto> combinationElements;
}
