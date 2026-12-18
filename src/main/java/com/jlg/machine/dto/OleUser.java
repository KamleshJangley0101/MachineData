package com.jlg.machine.dto;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

/**
 * @author jhines
 * 
 *         This class represents the user data returned from Oracle to OLE.
 *
 */
@JsonInclude(Include.NON_EMPTY)
@Data
public class OleUser {

	private String login;
	private String email;
	private String id;
	private String erpEnvironment;
	private String site;
	private String companyNumber;
	private String enterpriseCode;
	private String languageCode;
	private String defaultShipto;
	private String defaultOrderType;
	private int defaultOrderServiceLevel;
	private String defaultTermsCode;
	private String defaultWarehouse;
	private String sellingWarehouse;
	private String defaultShippingInstructions;
	private String defaultFreight;
	private String defaultFreight2;
	private String defaultShipVia;
	private String defaultShipVia2;
	private String defaultStoreId;
	private String currencyCode;
	private boolean placeOrderAllowed;
	private boolean changeShiptoAddressAllowed;
	private boolean changeDefaultShiptoAllowed;
	private String mapicsEnvironment;
	private boolean storeIdReq;
	private String taxSuffix;
	private ATGAddress billTo;
	private ATGAddress shipTo;
	private boolean suspended;
	private boolean freightQuoteUser;
	private String priceBookId;
	private String serviceMessage;
	private boolean activeClearSkySubscription;
	private String accountType;
	private List<String> oleRoles = new ArrayList<String>();

	
	public OleUser() {
		super();
	}

	public OleUser(String serviceMessage) {
		super();
		this.serviceMessage = serviceMessage;
	}

	public boolean isActiveClearSkySubscription() {
		return activeClearSkySubscription;
	}

	public void setActiveClearSkySubscription(boolean activeClearSkySubscription) {
		this.activeClearSkySubscription = activeClearSkySubscription;
	}

}
