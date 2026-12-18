package com.jlg.machine.dto;

import java.util.List;

import lombok.Data;

@Data
public class GetMachineSNsResponse {
	
	private List<ClearskySN> machines;

}
