/**
 * 
 */
package com.jlg.machine.dto;

import java.util.List;

/**
 * @author jhines
 *
 */
public class Hierarchy {

	private String parentCustomerNumber;
	private List<Child> children;
	public String getParentCustomerNumber() {
		return parentCustomerNumber;
	}
	public void setParentCustomerNumber(String parentCustomerNumber) {
		this.parentCustomerNumber = parentCustomerNumber;
	}
	public List<Child> getChildren() {
		return children;
	}
	public void setChildren(List<Child> children) {
		this.children = children;
	}
	public Hierarchy() {
		super();
	}
	public Hierarchy(String parentCustomerNumber, List<Child> children) {
		super();
		this.parentCustomerNumber = parentCustomerNumber;
		this.children = children;
	}
	
	
}
