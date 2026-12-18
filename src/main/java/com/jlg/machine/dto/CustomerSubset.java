package com.jlg.machine.dto;

import java.util.List;

public class CustomerSubset {

	private String customerNumber;
	private List<MachineSubSet> machines;
	
	public String getCustomerNumber() {
		return customerNumber;
	}
	public void setCustomerNumber(String customerNumber) {
		this.customerNumber = customerNumber;
	}
	
	public List<MachineSubSet> getMachines() {
		return machines;
	}
	public void setMachines(List<MachineSubSet> machines) {
		this.machines = machines;
	}
	public CustomerSubset() {
		super();
	}
}
