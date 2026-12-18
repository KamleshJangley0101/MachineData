package com.jlg.machine.dto;

import java.util.List;

public class Customer {

	private String customerNumber;
	private List<Machine> machines;
	public String getCustomerNumber() {
		return customerNumber;
	}
	public void setCustomerNumber(String customerNumber) {
		this.customerNumber = customerNumber;
	}
	public List<Machine> getMachines() {
		return machines;
	}
	public void setMachines(List<Machine> machines) {
		this.machines = machines;
	}
	public Customer() {
		super();
	}
}
