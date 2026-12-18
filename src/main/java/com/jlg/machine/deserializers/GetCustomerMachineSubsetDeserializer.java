/**
 * 
 */
package com.jlg.machine.deserializers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.jlg.machine.dto.CustomerSubset;
import com.jlg.machine.dto.GetMachinesSubsetByCustomersResponse;
import com.jlg.machine.dto.Location;
import com.jlg.machine.dto.MachineSubSet;


/**
 * @author jhines
 *
 */
public class GetCustomerMachineSubsetDeserializer extends StdDeserializer<GetMachinesSubsetByCustomersResponse> {

	private static Logger LOG = LoggerFactory.getLogger(GetCustomerMachineSubsetDeserializer.class);
	private static final long serialVersionUID = 1L;
	
	protected GetCustomerMachineSubsetDeserializer(Class<?> vc) {
		super(vc);
	}
	
	public GetCustomerMachineSubsetDeserializer() {
		this(null);
	}

	@Override
	public GetMachinesSubsetByCustomersResponse deserialize(JsonParser jp, DeserializationContext ctxt)
			throws IOException, JsonProcessingException 
	{
		LOG.info("START GetCustomerMachineDetailsDeserializer");
		JsonNode node = jp.getCodec().readTree(jp);
		
		GetMachinesSubsetByCustomersResponse response = new GetMachinesSubsetByCustomersResponse();
		List<CustomerSubset> customers = new ArrayList<CustomerSubset>();
		
		ArrayNode results = (ArrayNode) node.get("oleResults"); 
		
		if (results.isArray())
    	{
    		for (final JsonNode resultNode : results) 
    		{
    			CustomerSubset customer = new CustomerSubset();
    			List<MachineSubSet> machines = new ArrayList<MachineSubSet>();
    			
    			if (resultNode.has("customerNumber")) {customer.setCustomerNumber((resultNode.get("customerNumber").textValue()));}
    						
    			ArrayNode machinesNode = (ArrayNode) resultNode.get("machines");
    			if (machinesNode.isArray())
    	    	{
    	    		for (final JsonNode machineNode : machinesNode) 
    	    		{
    	    			MachineSubSet machineObj = new MachineSubSet();    	    			
    	    			JsonNode machine = machineNode.get("machine");
    	    			if (machine.has("dateTime")) {machineObj.setDateTime(machine.get("dateTime").textValue());}
    	    			if (machine.has("unitInstallDateTime")) {machineObj.setUnitInstallDateTime(machine.get("unitInstallDateTime").textValue());}
    	    			if (machine.has("oemName")) {machineObj.setOemName(machine.get("oemName").textValue());}
	    				if (machine.has("serialNumber")) {machineObj.setSerialNumber(machine.get("serialNumber").textValue());}
	    				if (machine.has("companyName")) {machineObj.setCompanyName(machine.get("companyName").textValue());}
	    				if (machine.has("model")) {machineObj.setModel(machine.get("model").textValue());}
	    				if (machine.has("modelType")) {machineObj.setModelType(machine.get("modelType").textValue());}
	    				if (machine.has("equipmentId")) {machineObj.setEquipmentId(machine.get("equipmentId").textValue());}
	    				if (machine.has("engineStatus")) {machineObj.setEngineStatus(machine.get("engineStatus").booleanValue());}
	    				if (machine.has("location")) {
    	    				JsonNode locationNode = machine.get("location");
    	    				Location location = new Location();
    	    				if (locationNode.has("latitude")) {location.setLatitude(locationNode.get("latitude").decimalValue());}
    	    				if (locationNode.has("longitude")) {location.setLongitude(locationNode.get("longitude").decimalValue());}
    	    				if (locationNode.has("elevation")) {location.setElevation(locationNode.get("elevation").decimalValue());}
    	    				if (locationNode.has("units")) {location.setUnits(locationNode.get("units").textValue());}
    	    				machineObj.setLocation(location);
    	    			}
    	    			
    	    			if(StringUtils.isNotBlank(machineObj.getSerialNumber()))
	    				{
    	    				// This is to prevent sending machines with no data
    	    				machines.add(machineObj);
	    				}
    	    		}
    	    		customer.setMachines(machines);
    	    	}
    			customers.add(customer);
    		}
    	}
		response.setCustomers(customers);
		
    	LOG.info("END GetCustomerMachineDetailsDeserializer");
        return response;
	}
}
