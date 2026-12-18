package com.jlg.machine.dto;

import java.util.List;

import lombok.Data;

@Data
public class MachineFeatureConfigRequest {

    private Integer source;
    private String cn;
    private String machineSn;
    private List<String> featureList;
}
