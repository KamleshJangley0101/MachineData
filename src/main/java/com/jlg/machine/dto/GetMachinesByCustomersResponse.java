package com.jlg.machine.dto;

import java.util.List;

public class GetMachinesByCustomersResponse {

	private List<Customer> customers;
	
	public List<Customer> getCustomers() {
		return customers;
	}

	public void setCustomers(List<Customer> customers) {
		this.customers = customers;
	}



	public GetMachinesByCustomersResponse() {
		super();
	}
}
