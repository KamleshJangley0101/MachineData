package com.jlg.machine.dto;

public class CMProvision {
	
	private String oleUserId;
	private String cmSerialNumber;
	private String machineSerialNumber;
	public String getOleUserId() {
		return oleUserId;
	}
	public void setOleUserId(String oleUserId) {
		this.oleUserId = oleUserId;
	}
	public String getCmSerialNumber() {
		return cmSerialNumber;
	}
	public void setCmSerialNumber(String cmSerialNumber) {
		this.cmSerialNumber = cmSerialNumber;
	}
	public String getMachineSerialNumber() {
		return machineSerialNumber;
	}
	public void setMachineSerialNumber(String machineSerialNumber) {
		this.machineSerialNumber = machineSerialNumber;
	}
	public CMProvision() {
		super();
	}
	@Override
	public String toString() {
		return "CMProvision [oleUserId=" + oleUserId + ", cmSerialNumber=" + cmSerialNumber + ", machineSerialNumber="
				+ machineSerialNumber + "]";
	}

	

}
