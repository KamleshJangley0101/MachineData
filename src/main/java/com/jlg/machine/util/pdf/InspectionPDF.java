package com.jlg.machine.util.pdf;

import java.util.List;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

public class InspectionPDF {

	//++Need to take the full XML data and trim it down to just what fields are needed in the PDF.
	//++Then update Service to use this class, populated with dummy data as if it was got from the DB
	//Update new mpdi_pdf.xsl file to use new fields from updated POJO
	//Hopefully the tempFile generates a file and the bytes get returned in the Controller to download
	
	private String machineMake; //Get from lookup
	private String serialNumber; //VIN
	private String assetNumber; //Field2
	private String machineModel; 
	private String hourMeterReading;
	private String inspectionDate; //Release date
	@JacksonXmlElementWrapper(localName = "items")
	@JacksonXmlProperty(localName = "item")
	private List<InspectionItem> items;
	@JacksonXmlElementWrapper(localName = "itemPhotos")
	@JacksonXmlProperty(localName = "photo")
	private List<ItemPhoto> itemPhotos;
	private String customerName;
	private String customerAddress1;
	private String customerAddress2;
	
	public InspectionPDF() {
		
	}

	public InspectionPDF(String machineMake, String serialNumber, String assetNumber, String machineModel,
			String hourMeterReading, String inspectionDate, List<InspectionItem> items, List<ItemPhoto> itemPhotos,
			String customerName, String customerAddress1, String customerAddress2) {
		super();
		this.machineMake = machineMake;
		this.serialNumber = serialNumber;
		this.assetNumber = assetNumber;
		this.machineModel = machineModel;
		this.hourMeterReading = hourMeterReading;
		this.inspectionDate = inspectionDate;
		this.items = items;
		this.itemPhotos = itemPhotos;
		this.customerName = customerName;
		this.customerAddress1 = customerAddress1;
		this.customerAddress2 = customerAddress2;
	}

	public String getMachineMake() {
		return machineMake;
	}

	public void setMachineMake(String machineMake) {
		this.machineMake = machineMake;
	}

	public String getSerialNumber() {
		return serialNumber;
	}

	public void setSerialNumber(String serialNumber) {
		this.serialNumber = serialNumber;
	}

	public String getAssetNumber() {
		return assetNumber;
	}

	public void setAssetNumber(String assetNumber) {
		this.assetNumber = assetNumber;
	}

	public String getMachineModel() {
		return machineModel;
	}

	public void setMachineModel(String machineModel) {
		this.machineModel = machineModel;
	}

	public String getHourMeterReading() {
		return hourMeterReading;
	}

	public void setHourMeterReading(String hourMeterReading) {
		this.hourMeterReading = hourMeterReading;
	}

	public String getInspectionDate() {
		return inspectionDate;
	}

	public void setInspectionDate(String inspectionDate) {
		this.inspectionDate = inspectionDate;
	}

	public List<InspectionItem> getItems() {
		return items;
	}

	public void setItems(List<InspectionItem> items) {
		this.items = items;
	}

	public List<ItemPhoto> getItemPhotos() {
		return itemPhotos;
	}

	public void setItemPhotos(List<ItemPhoto> itemPhotos) {
		this.itemPhotos = itemPhotos;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getCustomerAddress1() {
		return customerAddress1;
	}

	public void setCustomerAddress1(String customerAddress1) {
		this.customerAddress1 = customerAddress1;
	}

	public String getCustomerAddress2() {
		return customerAddress2;
	}

	public void setCustomerAddress2(String customerAddress2) {
		this.customerAddress2 = customerAddress2;
	}

	
	
}
