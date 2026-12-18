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
import com.jlg.machine.dto.Customer;
import com.jlg.machine.dto.GetMachinesByCustomersResponse;
import com.jlg.machine.dto.Location;
import com.jlg.machine.dto.Machine;
import com.jlg.machine.dto.MachineDetail;


/**
 * @author jhines
 *
 */
public class GetCustomerMachineDetailsDeserializer extends StdDeserializer<GetMachinesByCustomersResponse> {

	private static Logger LOG = LoggerFactory.getLogger(GetCustomerMachineDetailsDeserializer.class);
	private static final long serialVersionUID = 1L;
	
	protected GetCustomerMachineDetailsDeserializer(Class<?> vc) {
		super(vc);
	}
	
	public GetCustomerMachineDetailsDeserializer() {
		this(null);
	}

	@Override
	public GetMachinesByCustomersResponse deserialize(JsonParser jp, DeserializationContext ctxt)
			throws IOException, JsonProcessingException 
	{
		LOG.info("START GetCustomerMachineDetailsDeserializer");
		JsonNode node = jp.getCodec().readTree(jp);
		
		GetMachinesByCustomersResponse response = new GetMachinesByCustomersResponse();
		List<Customer> customers = new ArrayList<Customer>();
		
		ArrayNode results = (ArrayNode) node.get("oleResults"); 
		
		if (results.isArray())
    	{
    		for (final JsonNode resultNode : results) 
    		{
    			Customer customer = new Customer();
    			List<Machine> machines = new ArrayList<Machine>();
    			
    			if (resultNode.has("customerNumber")) {customer.setCustomerNumber((resultNode.get("customerNumber").textValue()));}
    						
    			ArrayNode machinesNode = (ArrayNode) resultNode.get("machines");
    			if (machinesNode.isArray())
    	    	{
    	    		for (final JsonNode machineNode : machinesNode) 
    	    		{
    	    			Machine machineObj = new Machine();    	    			
    	    			JsonNode machine = machineNode.get("machine");
    	    			if (machine.has("header")) 
    	    			{
    	    				JsonNode header = machine.get("header");
    	    				if (header.has("oemName")) {machineObj.setOemName(header.get("oemName").textValue());}
    	    				if (header.has("serialNumber")) {machineObj.setSerialNumber(header.get("serialNumber").textValue());}
    	    				if (header.has("companyName")) {machineObj.setCompanyName(header.get("companyName").textValue());}
    	    				if (header.has("model")) {machineObj.setModel(header.get("model").textValue());}
    	    				if (header.has("modelType")) {machineObj.setModelType(header.get("modelType").textValue());}
    	    				if (header.has("equipmentId")) {machineObj.setEquipmentId(header.get("equipmentId").textValue());}
    	    			}
    	    			
    	    			if (machine.has("details")) 
    	    			{
    	    				List<MachineDetail> machineDetails = new ArrayList<MachineDetail>();
    	    				ArrayNode details = (ArrayNode) machine.get("details");
    	    				for (final JsonNode detailsNode : details) 
    	    	    		{
    	    					MachineDetail machineDetail = new MachineDetail();
    	    					if (detailsNode.has("dateTime")) {machineDetail.setDateTime(detailsNode.get("dateTime").textValue());}
    	    					if (detailsNode.has("timeSinceRegen")) {machineDetail.setTimeSinceRegen(detailsNode.get("timeSinceRegen").textValue());}
    	    					if (detailsNode.has("fuelLevel")) {machineDetail.setFuelLevel(detailsNode.get("fuelLevel").decimalValue());}
    	    					if (detailsNode.has("requestedSpeedLimit")) {machineDetail.setRequestedSpeedLimit(detailsNode.get("requestedSpeedLimit").decimalValue());}
    	    					if (detailsNode.has("oilPressure")) {machineDetail.setOilPressure(detailsNode.get("oilPressure").decimalValue());}
    	    					if (detailsNode.has("fuelDeliveryPressure")) {machineDetail.setFuelDeliveryPressure(detailsNode.get("fuelDeliveryPressure").decimalValue());}
    	    					if (detailsNode.has("cumulativeIdleHours")) {machineDetail.setCumulativeIdleHours(detailsNode.get("cumulativeIdleHours").textValue());}
    	    					if (detailsNode.has("intakeManifold1Temperature")) {machineDetail.setIntakeManifold1Temperature(detailsNode.get("intakeManifold1Temperature").decimalValue());}
    	    					if (detailsNode.has("scrOutletNox")) {machineDetail.setScrOutletNox(detailsNode.get("scrOutletNox").decimalValue());}
    	    					if (detailsNode.has("engineStatus")) {machineDetail.setEngineStatus(detailsNode.get("engineStatus").booleanValue());}
    	    					if (detailsNode.has("engineIdleFuelUsed")) {machineDetail.setEngineIdleFuelUsed(detailsNode.get("engineIdleFuelUsed").decimalValue());}
    	    					if (detailsNode.has("engineLoad")) {machineDetail.setEngineLoad(detailsNode.get("engineLoad").decimalValue());}
    	    					if (detailsNode.has("fuelConsumptionRate")) {machineDetail.setFuelConsumptionRate(detailsNode.get("fuelConsumptionRate").decimalValue());}
    	    					if (detailsNode.has("coolantTemperature")) {machineDetail.setCoolantTemperature(detailsNode.get("coolantTemperature").decimalValue());}
    	    					if (detailsNode.has("defRemaining")) {machineDetail.setDefRemaining(detailsNode.get("defRemaining").decimalValue());}
    	    					if (detailsNode.has("defTemperature")) {machineDetail.setDefTemperature(detailsNode.get("defTemperature").decimalValue());}
    	    					if (detailsNode.has("intercoolerTemperature")) {machineDetail.setIntercoolerTemperature(detailsNode.get("intercoolerTemperature").textValue());}
    	    					if (detailsNode.has("engineSpeed")) {machineDetail.setEngineSpeed(detailsNode.get("engineSpeed").decimalValue());}
    	    					if (detailsNode.has("scrForcedStatus")) {machineDetail.setScrForcedStatus(detailsNode.get("scrForcedStatus").decimalValue());}
    	    					if (detailsNode.has("stateOfCharge")) {machineDetail.setStateOfCharge(detailsNode.get("stateOfCharge").textValue());}
    	    					if (detailsNode.has("intakeManifold1Pressure")) {machineDetail.setIntakeManifold1Pressure(detailsNode.get("intakeManifold1Pressure").decimalValue());}
    	    					if (detailsNode.has("turboIntakePressure")) {machineDetail.setTurboIntakePressure(detailsNode.get("turboIntakePressure").decimalValue());}
    	    					if (detailsNode.has("throttlePosition")) {machineDetail.setThrottlePosition(detailsNode.get("throttlePosition").textValue());}
    	    					if (detailsNode.has("batteryVoltage")) {machineDetail.setBatteryVoltage(detailsNode.get("batteryVoltage").textValue());}
    	    					if (detailsNode.has("cumulativeOperatingHours")) {machineDetail.setCumulativeOperatingHours(detailsNode.get("cumulativeOperatingHours").textValue());}
    	    					if (detailsNode.has("scrCleanStatus")) {machineDetail.setScrCleanStatus(detailsNode.get("scrCleanStatus").decimalValue());}
    	    					if (detailsNode.has("torqueRequest")) {machineDetail.setTorqueRequest(detailsNode.get("torqueRequest").decimalValue());}
    	    					if (detailsNode.has("scrIntakeNox")) {machineDetail.setScrIntakeNox(detailsNode.get("scrIntakeNox").decimalValue());}    	    					
    	    					if (detailsNode.has("ecuTemperature")) {machineDetail.setEcuTemperature(detailsNode.get("ecuTemperature").textValue());}
    	    					if (detailsNode.has("barometricPressure")) {machineDetail.setBarometricPressure(detailsNode.get("barometricPressure").decimalValue());}
    	    					if (detailsNode.has("inletAirPressure")) {machineDetail.setInletAirPressure(detailsNode.get("inletAirPressure").textValue());}
    	    					if (detailsNode.has("desiredOperatingSpeed")) {machineDetail.setDesiredOperatingSpeed(detailsNode.get("desiredOperatingSpeed").textValue());}
    	    					if (detailsNode.has("turboIntakeTemperature")) {machineDetail.setTurboIntakeTemperature(detailsNode.get("turboIntakeTemperature").decimalValue());}
    	    					if (detailsNode.has("requestedTorque")) {machineDetail.setRequestedTorque(detailsNode.get("requestedTorque").decimalValue());}
    	    					
    	    					if (detailsNode.has("location")) {
    	    	    				JsonNode locationNode = detailsNode.get("location");
    	    	    				Location location = new Location();
    	    	    				if (locationNode.has("latitude")) {location.setLatitude(locationNode.get("latitude").decimalValue());}
    	    	    				if (locationNode.has("longitude")) {location.setLongitude(locationNode.get("longitude").decimalValue());}
    	    	    				if (locationNode.has("elevation")) {location.setElevation(locationNode.get("elevation").decimalValue());}
    	    	    				if (locationNode.has("units")) {location.setUnits(locationNode.get("units").textValue());}
    	    	    				machineDetail.setLocation(location);
    	    	    			}    	    					    	    					
    	    					machineDetails.add(machineDetail);
    	    	    		}
    	    				machineObj.setMachineDetails(machineDetails);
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
