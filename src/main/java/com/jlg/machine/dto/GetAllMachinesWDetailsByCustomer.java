/**
 * 
 */
package com.jlg.machine.dto;

import java.util.List;

/**
 * @author jhines
 *
 */
public class GetAllMachinesWDetailsByCustomer {
	
	private String customerNumber;
	private List<MachineData> machines;
	private EquipmentStatusResults results;
	private Hierarchy hierarchy;
	//private HashMap<String, Integer>  siteNetwork;
	private List<SiteNetwork> siteNetworks;
	
	public List<MachineData> getMachines() {
		return machines;
	}
	public void setMachines(List<MachineData> machines) {
		this.machines = machines;
	}
	public EquipmentStatusResults getResults() {
		return results;
	}
	public void setResults(EquipmentStatusResults results) {
		this.results = results;
	}
	
	
	public String getCustomerNumber() {
		return customerNumber;
	}
	public void setCustomerNumber(String customerNumber) {
		this.customerNumber = customerNumber;
	}
	
	
	public Hierarchy getHierarchy() {
		return hierarchy;
	}
	public void setHierarchy(Hierarchy hierarchy) {
		this.hierarchy = hierarchy;
	}
	
	
	
	public List<SiteNetwork> getSiteNetworks() {
		return siteNetworks;
	}
	public void setSiteNetworks(List<SiteNetwork> siteNetworks) {
		this.siteNetworks = siteNetworks;
	}
	public GetAllMachinesWDetailsByCustomer(String customerNumber, List<MachineData> machines,
			EquipmentStatusResults results, Hierarchy hierarchy) {
		super();
		this.customerNumber = customerNumber;
		this.machines = machines;
		this.results = results;
		this.hierarchy = hierarchy;
	}
	public GetAllMachinesWDetailsByCustomer() {
		super();
	}
}
