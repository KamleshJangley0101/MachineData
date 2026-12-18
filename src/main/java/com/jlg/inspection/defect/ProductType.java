package com.jlg.inspection.defect;

import java.util.HashMap;
import java.util.Map;

public class ProductType {

	private String productType;
	private int productTypeId;
	private Map<Integer, Component> componentsMap = new HashMap<Integer, Component>();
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
	public Map<Integer, Component> getComponentsMap() {
		return componentsMap;
	}
	public void setComponentsMap(Map<Integer, Component> componentsMap) {
		this.componentsMap = componentsMap;
	}
	public void updateComponentsMap(Integer componentId, Component component) {
		this.componentsMap.put(componentId, component);
	}
	public ProductType(String productType, int productTypeId) {
		super();
		this.productType = productType;
		this.productTypeId = productTypeId;
	}
	
	public ProductType(String productType, int productTypeId, Map<Integer, Component> componentsMap) {
		super();
		this.productType = productType;
		this.productTypeId = productTypeId;
		this.componentsMap = componentsMap;
	}
	public ProductType() {
		super();
	}
}
