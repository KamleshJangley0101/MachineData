/**
 * 
 */
package com.jlg.machine.deserializers;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.jlg.machine.dto.Address;
import com.jlg.machine.dto.GetAddressResponse;


/**
 * @author jhines
 *
 */
public class GetAddressResponseDeserializer extends StdDeserializer<GetAddressResponse> {

	private static Logger LOG = LoggerFactory.getLogger(GetAddressResponseDeserializer.class);
	private static final long serialVersionUID = 1L;
	
	protected GetAddressResponseDeserializer(Class<?> vc) {
		super(vc);
	}
	
	public GetAddressResponseDeserializer() {
		this(null);
	}

	@Override
	public GetAddressResponse deserialize(JsonParser jp, DeserializationContext ctxt)
			throws IOException, JsonProcessingException 
	{
		LOG.info("START Get Address");
		JsonNode node = jp.getCodec().readTree(jp);	
		GetAddressResponse response = new GetAddressResponse();
		Address address = new Address();
		ArrayNode resourceSets = (ArrayNode) node.get("resourceSets");
	
		if (resourceSets.isArray())
    	{
    		for (final JsonNode resourceSetNode : resourceSets) 
    		{
    			ArrayNode resources = (ArrayNode) resourceSetNode.get("resources");
    			if (resources.isArray())
    	    	{
    	    		for (final JsonNode resourceNode : resources) 
    	    		{
    	    			if (resourceNode.has("address")) {
    	    				final JsonNode addressNode = resourceNode.get("address");
    	    				if (addressNode.has("addressLine")) {address.setAddressLine(addressNode.get("addressLine").textValue());}
    	    				if (addressNode.has("adminDistrict")) {address.setCity(addressNode.get("adminDistrict").textValue());}
    	    				if (addressNode.has("adminDistrict2")) {address.setCounty(addressNode.get("adminDistrict2").textValue());}
    	    				if (addressNode.has("countryRegion")) {address.setCountryRegion(addressNode.get("countryRegion").textValue());}
    	    				if (addressNode.has("locality")) {address.setCity(addressNode.get("locality").textValue());}
    	    				if (addressNode.has("postalCode")) {address.setPostalCode(addressNode.get("postalCode").textValue());}
    	    				if (addressNode.has("formattedAddress")) {address.setFormattedAddress(addressNode.get("formattedAddress").textValue());}
    	    			}
    	    		}
    	    	}	    			
    	    }
    	}
		response.setAddress(address);
    	LOG.info("END Get Address");
        return response;
	}
}
