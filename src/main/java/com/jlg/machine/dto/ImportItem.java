/**
 * 
 */
package com.jlg.machine.dto;

import java.math.BigInteger;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author jhines
 *
 */
@JsonInclude(Include.NON_EMPTY)
public class ImportItem {
	
	private String cmsn;
	private BigInteger eid;
	private BigInteger iccid;
	private String manfDate;
	private String simId;
	
	
	
	public String getCmsn() {
		return cmsn;
	}



	public void setCmsn(String cmsn) {
		this.cmsn = cmsn;
	}



	public BigInteger getEid() {
		return eid;
	}



	public void setEid(BigInteger eid) {
		this.eid = eid;
	}



	public BigInteger getIccid() {
		return iccid;
	}



	public void setIccid(BigInteger iccid) {
		this.iccid = iccid;
	}



	public String getManfDate() {
		return manfDate;
	}



	public void setManfDate(String manfDate) {
		this.manfDate = manfDate;
	}



	public ImportItem() {
		super();
	}
	public String getSimId() {
		return simId;
	}

	public void setSimId(String simId) {
		this.simId = simId;
	}



	public ImportItem(String cmsn, BigInteger eid, BigInteger iccid, String manfDate) {
		super();
		this.cmsn = cmsn;
		this.eid = eid;
		this.iccid = iccid;
		this.manfDate = manfDate;
	}



	public ImportItem(String cmsn, String manfDate, String simId) {
		super();
		this.cmsn = cmsn;
		this.manfDate = manfDate;
		this.simId = simId;
	}
	
	

	
	
}
