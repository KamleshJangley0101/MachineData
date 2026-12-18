package com.jlg.inspection.defect;

public class SubComponents {
	
	private String subComponent;
	private int subComponentId;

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
	public SubComponents() {
		super();
	}
	public SubComponents(String subComponent, int subComponentId) {
		super();
		this.subComponent = subComponent;
		this.subComponentId = subComponentId;
	}
}
