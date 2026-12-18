package com.jlg.machine.dto;

import lombok.Data;

@Data
public class DacFeatureConfig {

    private Boolean machineDisabled;
    private Boolean platformDisabled;
    private Boolean machinePwrFuncDisabled;
    private Boolean platformPwrFuncDisabled;
    private Boolean creepTransport;
    private Boolean creep;
}
