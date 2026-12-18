package com.jlg.machine.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
"TrackingNumber",
"SerialNumber",
"OnlineDate",
"CurrentWarehouseID",
"InspectionStatus",
"RequestingWarehouseID",
"RequestingWarehouseDescription",
"ProductionWarehouse",
"ProductionWarehouseDescription",
"ProductCode",
"ModelName",
"ManufacturingLineID",
"ManufacturingLineDescription",
"MachineStatus",
"CustomerAvailableToShipDate",
"CustomerAssetNumber",
"CustomerNumber",
"CustomerName",
"Department",
"ShipToNumber",
"PendingSalesChangeStatus",
"ANumber",
"AConfiguration"
})
public class PDIMachine {
	
	@JsonProperty("TrackingNumber")
	private String trackingNumber;
	@JsonProperty("SerialNumber")
	private String serialNumber;
	@JsonProperty("OnlineDate")
	private String onlineDate;
	@JsonProperty("CurrentWarehouseID")
	private String currentWarehouseID;
	@JsonProperty("InspectionStatus")
	private String inspectionStatus;
	@JsonProperty("RequestingWarehouseID")
	private String requestingWarehouseID;
	@JsonProperty("RequestingWarehouseDescription")
	private String requestingWarehouseDescription;
	@JsonProperty("ProductionWarehouse")
	private String productionWarehouse;
	@JsonProperty("ProductionWarehouseDescription")
	private String productionWarehouseDescription;
	@JsonProperty("ProductCode")
	private String productCode;
	@JsonProperty("ModelName")
	private String modelName;
	@JsonProperty("ManufacturingLineID")
	private String manufacturingLineID;
	@JsonProperty("ManufacturingLineDescription")
	private String manufacturingLineDescription;
	@JsonProperty("MachineStatus")
	private String machineStatus;
	@JsonProperty("CustomerAvailableToShipDate")
	private String customerAvailableToShipDate;
	@JsonProperty("CustomerAssetNumber")
	private String customerAssetNumber;
	@JsonProperty("CustomerNumber")
	private String customerNumber;
	@JsonProperty("CustomerName")
	private String customerName;
	@JsonProperty("Department")
	private String department;
	@JsonProperty("ShipToNumber")
	private String shipToNumber;
	@JsonProperty("PendingSalesChangeStatus")
	private Object pendingSalesChangeStatus;
	@JsonProperty("ANumber")
	private String aNumber;
	@JsonProperty("AConfiguration")
	private List<PDIMachineConfig> aConfiguration;

	@JsonProperty("TrackingNumber")
	public String getTrackingNumber() {
	return trackingNumber;
	}

	@JsonProperty("TrackingNumber")
	public void setTrackingNumber(String trackingNumber) {
	this.trackingNumber = trackingNumber;
	}

	@JsonProperty("SerialNumber")
	public String getSerialNumber() {
	return serialNumber;
	}

	@JsonProperty("SerialNumber")
	public void setSerialNumber(String serialNumber) {
	this.serialNumber = serialNumber;
	}

	@JsonProperty("OnlineDate")
	public String getOnlineDate() {
	return onlineDate;
	}

	@JsonProperty("OnlineDate")
	public void setOnlineDate(String onlineDate) {
	this.onlineDate = onlineDate;
	}

	@JsonProperty("CurrentWarehouseID")
	public String getCurrentWarehouseID() {
	return currentWarehouseID;
	}

	@JsonProperty("CurrentWarehouseID")
	public void setCurrentWarehouseID(String currentWarehouseID) {
	this.currentWarehouseID = currentWarehouseID;
	}

	@JsonProperty("InspectionStatus")
	public String getInspectionStatus() {
	return inspectionStatus;
	}

	@JsonProperty("InspectionStatus")
	public void setInspectionStatus(String inspectionStatus) {
	this.inspectionStatus = inspectionStatus;
	}

	@JsonProperty("RequestingWarehouseID")
	public String getRequestingWarehouseID() {
	return requestingWarehouseID;
	}

	@JsonProperty("RequestingWarehouseID")
	public void setRequestingWarehouseID(String requestingWarehouseID) {
	this.requestingWarehouseID = requestingWarehouseID;
	}

	@JsonProperty("RequestingWarehouseDescription")
	public String getRequestingWarehouseDescription() {
	return requestingWarehouseDescription;
	}

	@JsonProperty("RequestingWarehouseDescription")
	public void setRequestingWarehouseDescription(String requestingWarehouseDescription) {
	this.requestingWarehouseDescription = requestingWarehouseDescription;
	}

	@JsonProperty("ProductionWarehouse")
	public String getProductionWarehouse() {
	return productionWarehouse;
	}

	@JsonProperty("ProductionWarehouse")
	public void setProductionWarehouse(String productionWarehouse) {
	this.productionWarehouse = productionWarehouse;
	}

	@JsonProperty("ProductionWarehouseDescription")
	public String getProductionWarehouseDescription() {
	return productionWarehouseDescription;
	}

	@JsonProperty("ProductionWarehouseDescription")
	public void setProductionWarehouseDescription(String productionWarehouseDescription) {
	this.productionWarehouseDescription = productionWarehouseDescription;
	}

	@JsonProperty("ProductCode")
	public String getProductCode() {
	return productCode;
	}

	@JsonProperty("ProductCode")
	public void setProductCode(String productCode) {
	this.productCode = productCode;
	}

	@JsonProperty("ModelName")
	public String getModelName() {
	return modelName;
	}

	@JsonProperty("ModelName")
	public void setModelName(String modelName) {
	this.modelName = modelName;
	}

	@JsonProperty("ManufacturingLineID")
	public String getManufacturingLineID() {
	return manufacturingLineID;
	}

	@JsonProperty("ManufacturingLineID")
	public void setManufacturingLineID(String manufacturingLineID) {
	this.manufacturingLineID = manufacturingLineID;
	}

	@JsonProperty("ManufacturingLineDescription")
	public String getManufacturingLineDescription() {
	return manufacturingLineDescription;
	}

	@JsonProperty("ManufacturingLineDescription")
	public void setManufacturingLineDescription(String manufacturingLineDescription) {
	this.manufacturingLineDescription = manufacturingLineDescription;
	}

	@JsonProperty("MachineStatus")
	public String getMachineStatus() {
	return machineStatus;
	}

	@JsonProperty("MachineStatus")
	public void setMachineStatus(String machineStatus) {
	this.machineStatus = machineStatus;
	}

	@JsonProperty("CustomerAvailableToShipDate")
	public String getCustomerAvailableToShipDate() {
	return customerAvailableToShipDate;
	}

	@JsonProperty("CustomerAvailableToShipDate")
	public void setCustomerAvailableToShipDate(String customerAvailableToShipDate) {
	this.customerAvailableToShipDate = customerAvailableToShipDate;
	}

	@JsonProperty("CustomerAssetNumber")
	public String getCustomerAssetNumber() {
	return customerAssetNumber;
	}

	@JsonProperty("CustomerAssetNumber")
	public void setCustomerAssetNumber(String customerAssetNumber) {
	this.customerAssetNumber = customerAssetNumber;
	}

	@JsonProperty("CustomerNumber")
	public String getCustomerNumber() {
	return customerNumber;
	}

	@JsonProperty("CustomerNumber")
	public void setCustomerNumber(String customerNumber) {
	this.customerNumber = customerNumber;
	}

	@JsonProperty("CustomerName")
	public String getCustomerName() {
	return customerName;
	}

	@JsonProperty("CustomerName")
	public void setCustomerName(String customerName) {
	this.customerName = customerName;
	}

	@JsonProperty("Department")
	public String getDepartment() {
	return department;
	}

	@JsonProperty("Department")
	public void setDepartment(String department) {
	this.department = department;
	}

	@JsonProperty("ShipToNumber")
	public String getShipToNumber() {
	return shipToNumber;
	}

	@JsonProperty("ShipToNumber")
	public void setShipToNumber(String shipToNumber) {
	this.shipToNumber = shipToNumber;
	}

	@JsonProperty("PendingSalesChangeStatus")
	public Object getPendingSalesChangeStatus() {
	return pendingSalesChangeStatus;
	}

	@JsonProperty("PendingSalesChangeStatus")
	public void setPendingSalesChangeStatus(Object pendingSalesChangeStatus) {
	this.pendingSalesChangeStatus = pendingSalesChangeStatus;
	}

	@JsonProperty("ANumber")
	public String getANumber() {
	return aNumber;
	}

	@JsonProperty("ANumber")
	public void setANumber(String aNumber) {
	this.aNumber = aNumber;
	}
	
	@JsonProperty("AConfiguration")
	public List<PDIMachineConfig> getAConfiguration() {
	return aConfiguration;
	}

	@JsonProperty("AConfiguration")
	public void setAConfiguration(List<PDIMachineConfig> aConfiguration) {
	this.aConfiguration = aConfiguration;
	}

	@Override
	public String toString() {
		return "PDIMachine [trackingNumber=" + trackingNumber + ", serialNumber=" + serialNumber + ", onlineDate="
				+ onlineDate + ", currentWarehouseID=" + currentWarehouseID + ", inspectionStatus=" + inspectionStatus
				+ ", requestingWarehouseID=" + requestingWarehouseID + ", requestingWarehouseDescription="
				+ requestingWarehouseDescription + ", productionWarehouse=" + productionWarehouse
				+ ", productionWarehouseDescription=" + productionWarehouseDescription + ", productCode=" + productCode
				+ ", modelName=" + modelName + ", manufacturingLineID=" + manufacturingLineID
				+ ", manufacturingLineDescription=" + manufacturingLineDescription + ", machineStatus=" + machineStatus
				+ ", customerAvailableToShipDate=" + customerAvailableToShipDate + ", customerAssetNumber="
				+ customerAssetNumber + ", customerNumber=" + customerNumber + ", customerName=" + customerName
				+ ", department=" + department + ", shipToNumber=" + shipToNumber + ", pendingSalesChangeStatus="
				+ pendingSalesChangeStatus + ", aNumber=" + aNumber + ", aConfiguration=" + aConfiguration + "]";
	}

	public PDIMachine() {
		super();
	}
	
}
