package com.jlg.inspection.dto;

import java.util.List;

import com.jlg.machine.dto.PDIMachine;

public class LoadPDIMachinesResponse {

	private int successfulMachinesAdded;
	private List<PDIMachine> failedMachines;
	public int getSuccessfulMachinesAdded() {
		return successfulMachinesAdded;
	}
	public void setSuccessfulMachinesAdded(int successfulMachinesAdded) {
		this.successfulMachinesAdded = successfulMachinesAdded;
	}
	public List<PDIMachine> getFailedMachines() {
		return failedMachines;
	}
	public void setFailedMachines(List<PDIMachine> failedMachines) {
		this.failedMachines = failedMachines;
	}
	public LoadPDIMachinesResponse() {
		super();
	}
	public LoadPDIMachinesResponse(int successfulMachinesAdded, List<PDIMachine> failedMachines) {
		super();
		this.successfulMachinesAdded = successfulMachinesAdded;
		this.failedMachines = failedMachines;
	}
	
}
