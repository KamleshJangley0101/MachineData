package com.jlg.inspection.dto;


import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "inspection_item_details", schema = "inspection")
@Data
public class InspectionItemDetail {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty(value = "inspectionItemDetailId", required = true)	
	private Long inspection_item_detail_id;
	@JsonProperty(value = "inspectionId", required = true)
	private Long inspection_id;
	@JsonProperty(value = "inspectionItemStatusId" , required = true)
	private Long inspection_item_status_id;
	@JsonProperty("defectCompositeCode")
	private String defect_composite_code;
	@JsonProperty(value = "inspectionItemId", required = true)	
	private Long inspection_item_id;
	@JsonProperty("sequence")
	private Long sequence;
	@JsonProperty("inspectionItemDetailImageName")
	private String inspection_item_detail_img_name;
	@JsonProperty("inspectionItemDetailInputValue")
	private String inspection_item_detail_input_value;
	
	public InspectionItemDetail() {
		super();
	}
	public InspectionItemDetail(Long inspection_id, Long inspection_item_status_id, String defect_composite_code,
			Long inspection_item_id, String inspection_item_detail_img_name) {
		super();
		this.inspection_id = inspection_id;
		this.inspection_item_status_id = inspection_item_status_id;
		this.defect_composite_code = defect_composite_code;
		this.inspection_item_id = inspection_item_id;
		this.inspection_item_detail_img_name = inspection_item_detail_img_name;
	}
	public InspectionItemDetail(Long inspection_item_detail_id, Long inspection_id, Long inspection_item_status_id,
			Long inspection_item_id) {
		super();
		this.inspection_item_detail_id = inspection_item_detail_id;
		this.inspection_id = inspection_id;
		this.inspection_item_status_id = inspection_item_status_id;
		this.inspection_item_id = inspection_item_id;
	}
	@Override
	public String toString() {
		return "InspectionItemDetail [inspection_item_detail_id=" + inspection_item_detail_id + ", inspection_id="
				+ inspection_id + ", inspection_item_status_id=" + inspection_item_status_id
				+ ", defect_composite_code=" + defect_composite_code + ", inspection_item_id=" + inspection_item_id
				+ ", sequence=" + sequence + ", inspection_item_detail_img_name=" + inspection_item_detail_img_name
				+ "]";
	}
}
