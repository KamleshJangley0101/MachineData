package com.jlg.machine.dto;

import lombok.Data;

@Data
public class ClusterGetLocalMachineRequest {
	
	private String sn; //Machine Serial Number
	private String cn = "1097801"; //Default to JLG Customer Number
	private String requestType = "asset"; // Default asset
	private String userID; // User Id from Okta
	public ClusterGetLocalMachineRequest(String sn) {
		super();
		this.sn = sn;
	}
	public ClusterGetLocalMachineRequest(String sn, String requestType) {
		super();
		this.sn = sn;
		this.requestType = requestType;
	}
}
