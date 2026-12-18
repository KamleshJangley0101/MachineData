package com.jlg.machine.dto;

public class SiteNetwork {
	
	private String name;
	private int total;
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public int getTotal() {
		return total;
	}
	public void setTotal(int total) {
		this.total = total;
	}
	public SiteNetwork() {
		super();
	}
	public SiteNetwork(String name, int total) {
		super();
		this.name = name;
		this.total = total;
	}
	

	
}
