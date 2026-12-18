package com.jlg.inspection.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class InspectionMachineSlim {
	
	@JsonProperty("serialNumber")
	private String serial_number;
	@JsonProperty("customerAssetNumber")
	private String customer_asset_number;
	@JsonProperty("shipToNumber")
	private String ship_to_number;
	@JsonProperty("location")
	private String department;
	@JsonProperty("xaStatus")
	private String machine_status;
	@JsonProperty("customerNumber")
	private String customer_number;
	@JsonProperty("customerName")
	private String customer_name;
	@JsonProperty("configuration")
	private String configuration;
	public String getSerial_number() {
		return serial_number;
	}
	public void setSerial_number(String serial_number) {
		this.serial_number = serial_number;
	}
	public String getCustomer_asset_number() {
		return customer_asset_number;
	}
	public void setCustomer_asset_number(String customer_asset_number) {
		this.customer_asset_number = customer_asset_number;
	}
	public String getShip_to_number() {
		return ship_to_number;
	}
	public void setShip_to_number(String ship_to_number) {
		this.ship_to_number = ship_to_number;
	}
	public String getDepartment() {
		return department;
	}
	public void setDepartment(String department) {
		this.department = department;
	}
	public String getMachine_status() {
		return machine_status;
	}
	public void setMachine_status(String machine_status) {
		this.machine_status = machine_status;
	}
	public String getCustomer_number() {
		return customer_number;
	}
	public void setCustomer_number(String customer_number) {
		this.customer_number = customer_number;
	}
	public String getCustomer_name() {
		return customer_name;
	}
	public void setCustomer_name(String customer_name) {
		this.customer_name = customer_name;
	}
	public String getConfiguration() {
		return configuration;
	}
	public void setConfiguration(String configuration) {
		this.configuration = configuration;
	}
	public InspectionMachineSlim() {
		super();
	}
	public InspectionMachineSlim(String serial_number, String customer_asset_number, String ship_to_number,
			String department, String machine_status, String customer_number, String customer_name,
			String configuration) {
		super();
		this.serial_number = serial_number;
		this.customer_asset_number = customer_asset_number;
		this.ship_to_number = ship_to_number;
		this.department = department;
		this.machine_status = machine_status;
		this.customer_number = customer_number;
		this.customer_name = customer_name;
		this.configuration = configuration;
	}
	

}
