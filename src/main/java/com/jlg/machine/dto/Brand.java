/**
 * 
 */
package com.jlg.machine.dto;

/**
 * @author jhines
 *
 */
public class Brand {

	private String brandId;
	private String brandName;
	public String getBrandId() {
		return brandId;
	}
	public void setBrandId(String brandId) {
		this.brandId = brandId;
	}
	public String getBrandName() {
		return brandName;
	}
	public void setBrandName(String brandName) {
		this.brandName = brandName;
	}
	public Brand() {
		super();
	}
	public Brand(String brandId, String brandName) {
		super();
		this.brandId = brandId;
		this.brandName = brandName;
	}
}
