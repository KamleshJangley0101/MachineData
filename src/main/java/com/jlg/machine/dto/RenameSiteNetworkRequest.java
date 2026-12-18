package com.jlg.machine.dto;

public class RenameSiteNetworkRequest {
	private String customerNumber;
	private String siteName;
	private String siteNetworkId;
	
	public String getCustomerNumber() {
		return customerNumber;
	}
	public void setCustomerNumber(String customerNumber) {
		this.customerNumber = customerNumber;
	}	
	
	public String getSiteNetworkId() {
		return siteNetworkId;
	}
	public void setSiteNetworkId(String siteNetworkId) {
		this.siteNetworkId = siteNetworkId;
	}
	
	public String getSiteName() {
		return siteName;
	}
	public void setSiteName(String siteName) {
		this.siteName = siteName;
	}
	public RenameSiteNetworkRequest() {
		super();
	}
	
	
}
