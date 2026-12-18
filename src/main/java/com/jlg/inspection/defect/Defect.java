package com.jlg.inspection.defect;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(Include.NON_EMPTY)
public class Defect {
	
	private Long treeVersion;
	private String productType;
	private Long productTypeId;
	private String component;
	private Long componentId;
	private String subComponent;
	private Long subComponentId;
	private String defectType;	
	private Long defectTypeId;

}
