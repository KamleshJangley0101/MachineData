package com.jlg.machine.dto;

import java.util.List;

import lombok.Data;

@Data
public class ConnectionModeRequest {

	private String cn;
	private List<String> machineSnList;
}
