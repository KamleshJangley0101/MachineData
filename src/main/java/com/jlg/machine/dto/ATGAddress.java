package com.jlg.machine.dto;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

/**
 * @author jhines
 *
 */
@JsonInclude(Include.NON_EMPTY)
@Data
public class ATGAddress {

	private String addressName;
	private String address1;
	private String address2;
	private String address3;
	private String city;
	private String state;
	private String postalCode;
	private String country;
	private String phoneNumber;
	private String customerNumber;
	private boolean active;
	private String id;
	private String contactName;
	private String shipToNumber;
}	