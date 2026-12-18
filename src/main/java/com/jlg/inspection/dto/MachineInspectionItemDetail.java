package com.jlg.inspection.dto;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.jlg.inspection.defect.Defect;

import lombok.Data;

@Data
@JsonInclude(Include.NON_EMPTY)
@JsonPropertyOrder({"inspectionItemDetailId", "inspectionId", "inspectionItemId", "description", "status", "statusId", "sequence", "imageName", "isInputRequired", "isImageRequired", "inputValue", "isAttachedImage", "defectCompositeCode", "defect", "comments"})
public class MachineInspectionItemDetail {
	
	private Long inspectionItemDetailId;
	private String description;
	private String status;
	private Long statusId;
	private Long sequence;
	private String imageName;
	private String isInputRequired;
	private String isImageRequired;
	private String inputValue;
	private Defect defect;
	private String defectCompositeCode;
	private int isAttachedImage;
	private List<InspectionItemDetailComment> comments = new ArrayList<InspectionItemDetailComment>();
	
	private Long inspectionId;
	private Long inspectionItemId;
	
	public MachineInspectionItemDetail() {
		super();
	}

	public MachineInspectionItemDetail(Long inspectionItemDetailId, String inputValue) {
		super();
		this.inspectionItemDetailId = inspectionItemDetailId;
		this.inputValue = inputValue;
	}
}
