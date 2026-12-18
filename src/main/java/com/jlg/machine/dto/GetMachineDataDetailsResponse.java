package com.jlg.machine.dto;

public class GetMachineDataDetailsResponse {

	private MachineData machineData;

	public MachineData getMachineData() {
		return machineData;
	}

	public void setMachineData(MachineData machineData) {
		this.machineData = machineData;
	}

	public GetMachineDataDetailsResponse(MachineData machineData) {
		super();
		this.machineData = machineData;
	}

	public GetMachineDataDetailsResponse() {
		super();
	}
}
