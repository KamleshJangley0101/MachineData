package com.jlg.inspection.dto;


import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "defect_product_types", schema = "inspection")
public class DefectProductType {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty("productTypeId")
	private Long product_type_id;
	@JsonProperty("productTypeName")
	private String product_type_name;
	
	public Long getProduct_type_id() {
		return product_type_id;
	}
	public void setProduct_type_id(Long product_type_id) {
		this.product_type_id = product_type_id;
	}
	public String getProduct_type_name() {
		return product_type_name;
	}
	public void setProduct_type_name(String product_type_name) {
		this.product_type_name = product_type_name;
	}
	public DefectProductType(Long product_type_id, String product_type_name) {
		super();
		this.product_type_id = product_type_id;
		this.product_type_name = product_type_name;
	}
	public DefectProductType() {
		super();
	}
	
	
}
