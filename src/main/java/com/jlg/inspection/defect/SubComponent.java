package com.jlg.inspection.defect;

import java.util.HashMap;
import java.util.Map;

public class SubComponent {
	
	private String subComponent;
	private int subComponentId;
	private Map<Integer, DefectType> defectTypesMap = new HashMap<Integer, DefectType>();
	public String getSubComponent() {
		return subComponent;
	}
	public void setSubComponent(String subComponent) {
		this.subComponent = subComponent;
	}
	public int getSubComponentId() {
		return subComponentId;
	}
	public void setSubComponentId(int subComponentId) {
		this.subComponentId = subComponentId;
	}
	public Map<Integer, DefectType> getDefectTypesMap() {
		return defectTypesMap;
	}
	public void setDefectTypesMap(Map<Integer, DefectType> defectTypesMap) {
		this.defectTypesMap = defectTypesMap;
	}
	public void updateDefectTypesMap(Integer defectTypeId, DefectType defectType) {
		this.defectTypesMap.put(defectTypeId,defectType);
	}
	public SubComponent() {
		super();
	}
	public SubComponent(String subComponent, int subComponentId) {
		super();
		this.subComponent = subComponent;
		this.subComponentId = subComponentId;
	}
	
	

}
