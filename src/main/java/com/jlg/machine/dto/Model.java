/**
 * 
 */
package com.jlg.machine.dto;

/**
 * @author jhines
 *
 */
public class Model {

	private String modelId;
	private String modelName;
	private Brand brand;
	
	public Brand getBrand() {
		return brand;
	}
	public void setBrand(Brand brand) {
		this.brand = brand;
	}
	public String getModelId() {
		return modelId;
	}
	public void setModelId(String modelId) {
		this.modelId = modelId;
	}
	public String getModelName() {
		return modelName;
	}
	public void setModelName(String modelName) {
		this.modelName = modelName;
	}
	public Model() {
		super();
	}
	public Model(String modelId, String modelName, Brand brand) {
		super();
		this.modelId = modelId;
		this.modelName = modelName;
		this.brand = brand;
	}
}
