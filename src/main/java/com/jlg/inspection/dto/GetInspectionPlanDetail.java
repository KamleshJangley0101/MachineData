package com.jlg.inspection.dto;

public class GetInspectionPlanDetail {
	
	private String name;
	private String description;
	private String sequence;
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getSequence() {
		return sequence;
	}
	public void setSequence(String sequence) {
		this.sequence = sequence;
	}
	public GetInspectionPlanDetail() {
		super();
	}
	@Override
	public String toString() {
		return "GetInspectionDetail [name=" + name + ", description=" + description + ", sequence=" + sequence + "]";
	}
	
	

}
