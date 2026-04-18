package com.cosmicdeflation.cryptogenerator.dto;

import com.cosmicdeflation.cryptogenerator.enums.CombinationMode;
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
public class SimulationParamDto {

  private String name;
  private List<String> values;
  private CombinationMode combinationMode; // Optional: if null, defaults to CARTESIAN
  private String group; // Used for INDEXED mode to group lists that should be combined by position

}
