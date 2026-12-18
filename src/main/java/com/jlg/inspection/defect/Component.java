package com.jlg.inspection.defect;

import java.util.HashMap;
import java.util.Map;

public class Component {
	
	private String component;
	private int componentId;
	private Map<Integer, SubComponent> subComponentsMap = new HashMap<Integer, SubComponent>();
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
	
	public Map<Integer, SubComponent> getSubComponentsMap() {
		return subComponentsMap;
	}
	public void setSubComponentsMap(Map<Integer, SubComponent> subComponentsMap) {
		this.subComponentsMap = subComponentsMap;
	}
	public void updateSubComponentsMap(Integer subComponentId, SubComponent subComponent) {
		this.subComponentsMap.put(subComponentId, subComponent);
	}
	public Component() {
		super();
	}
	public Component(String component, int componentId, Map<Integer, SubComponent> subComponentsMap) {
		super();
		this.component = component;
		this.componentId = componentId;
		this.subComponentsMap = subComponentsMap;
	}
	public Component(String component, int componentId) {
		super();
		this.component = component;
		this.componentId = componentId;
	}
	
}
