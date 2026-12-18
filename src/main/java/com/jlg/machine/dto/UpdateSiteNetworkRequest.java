package com.jlg.machine.dto;

public class UpdateSiteNetworkRequest {
	private String customerNumber;
	private String serialNumber;
	private String siteNetworkId;
	private boolean addToNetwork;
	
	public String getCustomerNumber() {
		return customerNumber;
	}
	public void setCustomerNumber(String customerNumber) {
		this.customerNumber = customerNumber;
	}
	public String getSerialNumber() {
		return serialNumber;
	}
	public void setSerialNumber(String serialNumber) {
		this.serialNumber = serialNumber;
	}	
	
	
	public String getSiteNetworkId() {
		return siteNetworkId;
	}
	public void setSiteNetworkId(String siteNetworkId) {
		this.siteNetworkId = siteNetworkId;
	}
	public boolean isAddToNetwork() {
		return addToNetwork;
	}
	public void setAddToNetwork(boolean addToNetwork) {
		this.addToNetwork = addToNetwork;
	}
	public UpdateSiteNetworkRequest() {
		super();
	}
	
	
}
