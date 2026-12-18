/**
 * 
 */
package com.jlg.machine.dto;

/**
 * @author jhines
 *
 */
public class GetAddressResponse {

	private Address address;

	public Address getAddress() {
		return address;
	}

	public void setAddress(Address address) {
		this.address = address;
	}

	public GetAddressResponse() {
		super();
	}

	public GetAddressResponse(Address address) {
		super();
		this.address = address;
	}
	
	
}
