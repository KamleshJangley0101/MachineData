package com.jlg.inspection.defect;

public class DefectType {
	
	private String defectType;
	private int defectTypeId;
	public String getDefectType() {
		return defectType;
	}
	public void setDefectType(String defectType) {
		this.defectType = defectType;
	}
	public int getDefectTypeId() {
		return defectTypeId;
	}
	public void setDefectTypeId(int defectTypeId) {
		this.defectTypeId = defectTypeId;
	}
	public DefectType(String defectType, int defectTypeId) {
		super();
		this.defectType = defectType;
		this.defectTypeId = defectTypeId;
	}
	public DefectType() {
		super();
	}
	
	

}
