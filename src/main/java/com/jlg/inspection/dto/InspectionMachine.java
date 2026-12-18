package com.jlg.inspection.dto;


import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "machines", schema = "inspection")
@Data
public class InspectionMachine {

	@Id
	@JsonProperty("serialNumber")
	private String serial_number;
	@JsonProperty("customerAssetNumber")
	private String customer_asset_number;
	@JsonProperty("modelName")
	private String model_name;
	@JsonProperty("makeName")
	private String make_name;
	@JsonProperty("shipToNumber")
	private String ship_to_number;
	@JsonProperty("location")
	private String department;
	@JsonProperty("productCode")
	private String product_code;
	@JsonProperty("machineStatus")
	private String machine_status;
	@JsonProperty("customerNumber")
	private String customer_number;
	@JsonProperty("customerName")
	private String customer_name;
	@JsonProperty("configuration")
	private String configuration;
	@JsonProperty("currentWarehouseId")
	private String currentwarehouse_id;
	@JsonProperty("machineHours")
	private String machine_hours;	
	@JsonProperty("createDate")
	private Timestamp create_date;
	@JsonProperty("lastUpdated")
	private Timestamp last_updated;
	@JsonProperty("createdBy")
	private String created_by;
	@JsonProperty("lastUpdatedBy")
	private String last_updated_by;
	
	public InspectionMachine() {
		super();
	}
	public InspectionMachine(String serial_number, String customer_asset_number,
			String model_name, String make_name, String ship_to_number, String department, String product_code,
			String machine_status, String customer_number, String customer_name, String configuration,
			String currentwarehouse_id, String machine_hours, Timestamp create_date, Timestamp last_updated,
			String created_by, String last_updated_by) {
		super();
		this.serial_number = serial_number;
		this.customer_asset_number = customer_asset_number;
		this.model_name = model_name;
		this.make_name = make_name;
		this.ship_to_number = ship_to_number;
		this.department = department;
		this.product_code = product_code;
		this.machine_status = machine_status;
		this.customer_number = customer_number;
		this.customer_name = customer_name;
		this.configuration = configuration;
		this.currentwarehouse_id = currentwarehouse_id;
		this.machine_hours = machine_hours;
		this.create_date = create_date;
		this.last_updated = last_updated;
		this.created_by = created_by;
		this.last_updated_by = last_updated_by;
	}
}
