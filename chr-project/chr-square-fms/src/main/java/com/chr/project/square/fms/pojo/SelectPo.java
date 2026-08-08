package com.chr.project.square.fms.pojo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SelectPo {
    private SelectDts pp;
    @Data
     public static class SelectDts{
         private double voltageLow;
         private double voltageUp;
         @JsonProperty("IRLow")
         private double IRLow;
         @JsonProperty("IRUp")
         private double IRUp;
         private double capacityLow;
         private double capacityUp;
    }
}
