package com.jlg.machine.dto;

import java.util.List;

import lombok.Data;

@Data
public class DigitalAccessControlRequest {

	private String userId;
	private Integer source;
	private String cn;
	private List<DACMachineRequest> machineSnList;
}