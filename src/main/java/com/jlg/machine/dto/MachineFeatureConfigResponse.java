package com.jlg.machine.dto;

import lombok.Data;

@Data
public class MachineFeatureConfigResponse {

    private String machineSn;
    private DacFeatureConfig dac;
    private ChargingIndicatorConfig chargingInd;
}
