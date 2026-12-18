package com.jlg.inspection.dto;

import java.sql.Timestamp;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "inspection_plan_items", schema = "inspection")
@Data
public class InspectionPlanItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty("inspectionPlanItemId")
	private Long inspection_plan_item_id;
	@JsonProperty("inspectionPlanId")
	private Long inspection_plan_id;
	@JsonProperty("inspectionItemId")
	private Long inspection_item_id;
	@JsonProperty("sequence")
	private Long sequence;
	@JsonProperty("isActive")
	private String active_flag = "Y";
	@JsonProperty("createDate")
	@CreationTimestamp
	private Timestamp create_date;
	
	public InspectionPlanItem() {
		super();	
	}
	
	public InspectionPlanItem(Long inspection_plan_id, Long inspection_item_id, Long sequence, String active_flag,
			Timestamp create_date) {
		super();
		this.inspection_plan_id = inspection_plan_id;
		this.inspection_item_id = inspection_item_id;
		this.sequence = sequence;
		this.active_flag = active_flag;
		this.create_date = create_date;
	}

	public InspectionPlanItem(Long inspection_plan_id, Long inspection_item_id, Long sequence) {
		super();
		this.inspection_plan_id = inspection_plan_id;
		this.inspection_item_id = inspection_item_id;
		this.sequence = sequence;
	}

	public InspectionPlanItem(Long inspection_plan_item_id, Long inspection_plan_id, Long inspection_item_id,
			Long sequence) {
		super();
		this.inspection_plan_item_id = inspection_plan_item_id;
		this.inspection_plan_id = inspection_plan_id;
		this.inspection_item_id = inspection_item_id;
		this.sequence = sequence;
	}
	
}
