package com.jlg.inspection.dto;


import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "product_code_lookup", schema = "inspection")
public class ProductCode {

	@Id
	@JsonProperty("productCode")
	private String product_code;
	@JsonProperty("productCodeDescription")
	@NotBlank(message = "productCodeDescription is required")
	private String product_code_description;
	@JsonProperty("inspectionPlanId")
	@NotNull(message = "inspectionPlanId is required")
	private long inspection_plan_id;	
	@JsonProperty("isActive")
	private String active_flag;	
	
	public long getInspection_plan_id() {
		return inspection_plan_id;
	}
	public void setInspection_plan_id(long inspection_plan_id) {
		this.inspection_plan_id = inspection_plan_id;
	}
	public String getProduct_code() {
		return product_code;
	}
	public void setProduct_code(String product_code) {
		this.product_code = product_code;
	}
	public String getProduct_code_description() {
		return product_code_description;
	}
	public void setProduct_code_description(String product_code_description) {
		this.product_code_description = product_code_description;
	}
	public ProductCode() {
		super();
	}
	
	public String getActive_flag() {
		return active_flag;
	}
	public void setActive_flag(String active_flag) {
		this.active_flag = active_flag;
	}
	public ProductCode(String product_code, String product_code_description, long inspection_plan_id) {
		super();
		this.product_code = product_code;
		this.product_code_description = product_code_description;
		this.inspection_plan_id = inspection_plan_id;
	}
	
}
