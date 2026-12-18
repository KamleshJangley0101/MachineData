package com.jlg.inspection.dto;


import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class InspectionMachineAConfig {

	private String serialNumber;
	private String currentStatus;
	private String customerAssetNumber;	
	@JsonProperty("aConfiguration")
	private List<MachineAConfig> aConfiguration;
	private String salesChangeCompany;
	private String salesChangeLineItemSequence;
	private String salesChangeOrderType;
	private String salesChangeQuote;
	public InspectionMachineAConfig() {
		super();
	}
}
