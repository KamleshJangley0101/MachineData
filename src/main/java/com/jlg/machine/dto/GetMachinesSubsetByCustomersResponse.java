package com.jlg.machine.dto;

import java.util.List;

public class GetMachinesSubsetByCustomersResponse {

	private List<CustomerSubset> customers;
	
	


	public List<CustomerSubset> getCustomers() {
		return customers;
	}




	public void setCustomers(List<CustomerSubset> customers) {
		this.customers = customers;
	}




	public GetMachinesSubsetByCustomersResponse() {
		super();
	}
}
