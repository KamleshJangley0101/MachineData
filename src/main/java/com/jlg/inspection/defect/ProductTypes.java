package com.jlg.inspection.defect;

public class ProductTypes {

	private String productType;
	private int productTypeId;

	public String getProductType() {
		return productType;
	}
	public void setProductType(String productType) {
		this.productType = productType;
	}
	public int getProductTypeId() {
		return productTypeId;
	}
	public void setProductTypeId(int productTypeId) {
		this.productTypeId = productTypeId;
	}
	
	public ProductTypes(String productType, int productTypeId) {
		super();
		this.productType = productType;
		this.productTypeId = productTypeId;
	}
	
	public ProductTypes() {
		super();
	}
}
