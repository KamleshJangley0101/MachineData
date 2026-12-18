package com.jlg.inspection.defect;

public class Components {
	
	private String component;
	private int componentId;
	public String getComponent() {
		return component;
	}
	public void setComponent(String component) {
		this.component = component;
	}
	public int getComponentId() {
		return componentId;
	}
	public void setComponentId(int componentId) {
		this.componentId = componentId;
	}
	
	public Components() {
		super();
	}
	
	public Components(String component, int componentId) {
		super();
		this.component = component;
		this.componentId = componentId;
	}
	
}
