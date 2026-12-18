/**
 * 
 */
package com.jlg.machine.deserializers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.jlg.machine.dto.ATGAddress;
import com.jlg.machine.dto.OleUser;


/**
 * @author jhines
 *
 */
public class ATGUserDeserializer extends StdDeserializer<OleUser> {

	private static Logger log = LoggerFactory.getLogger(ATGUserDeserializer.class);
	private static final long serialVersionUID = 1L;
	
	protected ATGUserDeserializer(Class<?> vc) {
		super(vc);
	}
	
	public ATGUserDeserializer() {
		this(null);
	}

	@Override
	public OleUser deserialize(JsonParser jp, DeserializationContext ctxt)
			throws IOException
	{
		log.info("START ATGUserDeserializer - deserialize");
		JsonNode node = jp.getCodec().readTree(jp);
		OleUser atgUser = new OleUser();
		List<String> oleRoles = new ArrayList<String>();
		
		if (node.has("id")) {atgUser.setId(node.get("id").textValue());}
		if (node.has("mapicsEnvironment")) {atgUser.setMapicsEnvironment(node.get("mapicsEnvironment").textValue());}
		if (node.has("defaultOrderServiceLevel")) {atgUser.setDefaultOrderServiceLevel(node.get("defaultOrderServiceLevel").asInt());}
		if (node.has("login")) {atgUser.setLogin(node.get("login").textValue());}
		if (node.has("email")) {atgUser.setEmail(node.get("email").textValue());}
		if (node.has("currencyCode")) {atgUser.setCurrencyCode(node.get("currencyCode").textValue());} //change to currencyCode
		if (node.has("companyNumber")) {atgUser.setCompanyNumber(node.get("companyNumber").textValue());}
		if (node.has("storeIdReq")) {atgUser.setStoreIdReq(node.get("storeIdReq").asBoolean());}
		if (node.has("defaultFreight2")) {atgUser.setDefaultFreight2(node.get("defaultFreight2").textValue());}
		if (node.has("defaultTermsCode")) {atgUser.setDefaultTermsCode(node.get("defaultTermsCode").textValue());}
		if (node.has("placeOrderAllowed")) {atgUser.setPlaceOrderAllowed(node.get("placeOrderAllowed").asBoolean());}
		if (node.has("taxSuffix")) {atgUser.setTaxSuffix(node.get("taxSuffix").textValue());}
		if (node.has("defaultWarehouse")) {atgUser.setDefaultWarehouse(node.get("defaultWarehouse").textValue());}
		if (node.has("enterpriseCode")) {atgUser.setEnterpriseCode(node.get("enterpriseCode").textValue());}
		if (node.has("accountType")) {atgUser.setAccountType(node.get("accountType").textValue());}
		if (node.has("priceBook")) {atgUser.setPriceBookId(node.get("priceBook").textValue());}
		// ATG name diff changeDefaultShiptoAddressAllowed
		if (node.has("changeDefaultShiptoAddressAllowed")) {atgUser.setChangeDefaultShiptoAllowed(node.get("changeDefaultShiptoAddressAllowed").asBoolean());}
		if (node.has("defaultShipVia")) {atgUser.setDefaultShipVia(node.get("defaultShipVia").textValue());}
		if (node.has("defaultShipVia2")) {atgUser.setDefaultShipVia2(node.get("defaultShipVia2").textValue());}
		if (node.has("defaultShippingInstructions")) {atgUser.setDefaultShippingInstructions(node.get("defaultShippingInstructions").textValue());}
		if (node.has("erpEnvironment")) {atgUser.setErpEnvironment(node.get("erpEnvironment").textValue());}
		if (node.has("languageCode")) {atgUser.setLanguageCode(node.get("languageCode").textValue());}
		if (node.has("sellingWarehouse")) {atgUser.setSellingWarehouse(node.get("sellingWarehouse").textValue());}		
		if (node.has("freightQuoteUser")) {atgUser.setFreightQuoteUser(node.get("freightQuoteUser").asBoolean());}
		if (node.has("suspended")) {atgUser.setSuspended(node.get("suspended").asBoolean());}
		if (node.has("changeShiptoAddressAllowed")) {atgUser.setChangeShiptoAddressAllowed(node.get("changeShiptoAddressAllowed").asBoolean());}
		// Was defaultOrderType now it's defaultSalesType
		if (node.has("defaultSalesType")) {atgUser.setDefaultOrderType(node.get("defaultSalesType").textValue());}
		if (node.has("defaultFreight")) {atgUser.setDefaultFreight(node.get("defaultFreight").textValue());}
		if (node.has("serviceMessage")) {atgUser.setServiceMessage(node.get("serviceMessage").textValue());}
		if (node.has("defaultStoreId")) {atgUser.setDefaultStoreId(node.get("defaultStoreId").textValue());}
		if (node.has("partTerms")) {atgUser.setDefaultTermsCode(node.get("partTerms").textValue());}
		if (node.has("shippingAddress")){ atgUser.setShipTo(buildAddress(node.get("shippingAddress")));}
		if (node.has("billingAddress")){ atgUser.setBillTo(buildAddress(node.get("billingAddress")));}
		if (node.has("clearSky")) {atgUser.setActiveClearSkySubscription(node.get("clearSky").asBoolean());}
		if (node.has("allRoles")) {
			if (node.get("allRoles").isArray())
	    	{
	    		for (final JsonNode listNode : node.get("allRoles")) 
	    		{
	    			oleRoles.add(listNode.get("name").textValue());					
	    	    }
	    	}
			atgUser.setOleRoles(oleRoles);
		}
		
		log.info("END ATGUserDeserializer - deserialize");
        return atgUser;
	}

	private ATGAddress buildAddress(JsonNode addressNode)
	{
		ATGAddress address = new ATGAddress();
		if (addressNode.has("id")) {address.setId(addressNode.get("id").textValue());}
		if (addressNode.has("shipToNumber")) {address.setShipToNumber(addressNode.get("shipToNumber").textValue());}
		if (addressNode.has("country")) {address.setCountry(addressNode.get("country").textValue());}
		if (addressNode.has("city")) {address.setCity(addressNode.get("city").textValue());}
		if (addressNode.has("address1")) {address.setAddress1(addressNode.get("address1").textValue());}
		if (addressNode.has("address2")) {address.setAddress2(addressNode.get("address2").textValue());}
		if (addressNode.has("address3")) {address.setAddress3(addressNode.get("address3").textValue());}
		if (addressNode.has("postalCode")) {address.setPostalCode(addressNode.get("postalCode").textValue());}
		if (addressNode.has("customerNumber")) {address.setCustomerNumber(addressNode.get("customerNumber").textValue());}
		if (addressNode.has("customerName")) {address.setAddressName(addressNode.get("customerName").textValue());}
		if (addressNode.has("state")) {address.setState(addressNode.get("state").textValue());}
		if (addressNode.has("activeFlag")) {address.setActive(addressNode.get("activeFlag").asBoolean());}
		if (addressNode.has("phoneNumber")) {address.setPhoneNumber(addressNode.get("phoneNumber").textValue());}
		if (addressNode.has("contactName")) {address.setContactName(addressNode.get("contactName").textValue());}
		return address;
	}
	
}
