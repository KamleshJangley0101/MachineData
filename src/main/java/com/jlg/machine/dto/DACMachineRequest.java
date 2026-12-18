package com.jlg.machine.dto;

import java.util.List;

import lombok.Data;

@Data
public class DACMachineRequest {

	private List<String> machineSns;
	private Integer reqDACLvl;
}