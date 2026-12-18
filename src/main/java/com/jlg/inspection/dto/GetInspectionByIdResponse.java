package com.jlg.inspection.dto;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
@JsonPropertyOrder({"inspectionId", "inspectionStatusId", "serialNumber", "model", "customerAssetNumber", "shipToNumber", "location", "xastatus", "customerNumber", "customerName", "inspectorUsername", "configuration", "inspectionTotals", "inspectionItemDetails"})
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetInspectionByIdResponse {
	
	@JsonProperty("inspectionId")
	private Long inspectionId;
	@JsonProperty("inspectionStatusId")
	private Long inspectionStatusId;
	@JsonProperty("serialNumber")
	private String serialNumber;
	@JsonProperty("customerAssetNumber")
	private String customerAssetNumber;
	@JsonProperty("shipToNumber")
	private String shipToNumber;
	@JsonProperty("location")
	private String location;
	@JsonProperty("xaStatus")
	private String xastatus;
	@JsonProperty("customerNumber")
	private String customerNumber;
	@JsonProperty("customerName")
	private String customerName;
	@JsonProperty("inspectorUsername")
	private String inspectorUsername;
	@JsonProperty("configuration")
	private String configuration;
	@JsonProperty("model")
	private String model;
	private GetInspectionTotals inspectionTotals;
	
	private List<MachineInspectionItemDetail> inspectionItemDetails = new ArrayList<MachineInspectionItemDetail>();
	
	public Long getInspectionId() {
		return inspectionId;
	}
	public void setInspectionId(Long inspectionId) {
		this.inspectionId = inspectionId;
	}
	public List<MachineInspectionItemDetail> getInspectionItemDetails() {
		return inspectionItemDetails;
	}
	public void setInspectionItemDetails(List<MachineInspectionItemDetail> inspectionItemDetails) {
		this.inspectionItemDetails = inspectionItemDetails;
	}	
	public String getSerialNumber() {
		return serialNumber;
	}
	public void setSerialNumber(String serialNumber) {
		this.serialNumber = serialNumber;
	}
	public String getCustomerAssetNumber() {
		return customerAssetNumber;
	}
	public void setCustomerAssetNumber(String customerAssetNumber) {
		this.customerAssetNumber = customerAssetNumber;
	}
	public String getShipToNumber() {
		return shipToNumber;
	}
	public void setShipToNumber(String shipToNumber) {
		this.shipToNumber = shipToNumber;
	}
	public String getLocation() {
		return location;
	}
	public void setLocation(String location) {
		this.location = location;
	}
	public String getXastatus() {
		return xastatus;
	}
	public void setXastatus(String xastatus) {
		this.xastatus = xastatus;
	}
	public String getCustomerNumber() {
		return customerNumber;
	}
	public void setCustomerNumber(String customerNumber) {
		this.customerNumber = customerNumber;
	}
	public String getCustomerName() {
		return customerName;
	}
	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}
	public String getConfiguration() {
		return configuration;
	}
	public void setConfiguration(String configuration) {
		this.configuration = configuration;
	}
	public String getModel() {
		return model;
	}
	public void setModel(String model) {
		this.model = model;
	}
	public GetInspectionByIdResponse() {
		super();
	}
	public Long getInspectionStatusId() {
		return inspectionStatusId;
	}
	public void setInspectionStatusId(Long inspectionStatusId) {
		this.inspectionStatusId = inspectionStatusId;
	}
	public String getInspectorUsername() {
		return inspectorUsername;
	}
	public void setInspectorUsername(String inspectorUsername) {
		this.inspectorUsername = inspectorUsername;
	}
	public GetInspectionByIdResponse(Long inspectionId, List<MachineInspectionItemDetail> inspectionItemDetails) {
		super();
		this.inspectionId = inspectionId;
		this.inspectionItemDetails = inspectionItemDetails;
	}
	
	public GetInspectionTotals getInspectionTotals() {
		return inspectionTotals;
	}
	public void setInspectionTotals(GetInspectionTotals inspectionTotals) {
		this.inspectionTotals = inspectionTotals;
	}
	public GetInspectionByIdResponse(Long inspectionId, String serialNumber, String customerAssetNumber,
			String shipToNumber, String location, String xastatus, String customerNumber, String customerName,
			String configuration, List<MachineInspectionItemDetail> inspectionItemDetails) {
		super();
		this.inspectionId = inspectionId;
		this.serialNumber = serialNumber;
		this.customerAssetNumber = customerAssetNumber;
		this.shipToNumber = shipToNumber;
		this.location = location;
		this.xastatus = xastatus;
		this.customerNumber = customerNumber;
		this.customerName = customerName;
		this.configuration = configuration;
		this.inspectionItemDetails = inspectionItemDetails;
	}	
}
