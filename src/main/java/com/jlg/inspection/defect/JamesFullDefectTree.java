package com.jlg.inspection.defect;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JamesFullDefectTree {
	
	private List<ProductTypes> productTypes;
	private Map<Integer, List<Components>> components = new HashMap<>();
	private Map<Integer, List<SubComponents>> subComponents = new HashMap<>();
	private Map<Integer, List<DefectType>> defects = new HashMap<>();
	
	public JamesFullDefectTree() {
		super();
	}
}
