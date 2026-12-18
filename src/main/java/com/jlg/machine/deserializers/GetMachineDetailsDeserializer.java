/**
 * 
 */
package com.jlg.machine.deserializers;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.jlg.machine.dto.EnvelopeHeatMap;
import com.jlg.machine.dto.GetMachineDataDetailsResponse;
import com.jlg.machine.dto.Location;
import com.jlg.machine.dto.MachineData;
import com.jlg.machine.dto.ModelTag;


/**
 * @author jhines
 *
 */
public class GetMachineDetailsDeserializer extends StdDeserializer<GetMachineDataDetailsResponse> {

	private static Logger LOG = LoggerFactory.getLogger(GetMachineDetailsDeserializer.class);
	private static final long serialVersionUID = 1L;
	//private static final String EQUIPMENT = "equipment";
	
	protected GetMachineDetailsDeserializer(Class<?> vc) {
		super(vc);
	}
	
	public GetMachineDetailsDeserializer() {
		this(null);
	}

	@Override
	public GetMachineDataDetailsResponse deserialize(JsonParser jp, DeserializationContext ctxt)
			throws IOException, JsonProcessingException 
	{
		LOG.info("START GetMachineDetailsDeserializer");
		JsonNode node = jp.getCodec().readTree(jp);
		GetMachineDataDetailsResponse response = new GetMachineDataDetailsResponse();		
		ArrayNode rows = (ArrayNode) node.get("rows");
	
		if (rows.isArray())
    	{
    		for (final JsonNode machineNode : rows) 
    		{
    			MachineData machineData = new MachineData();    			
    			if (machineNode.has("Company")) {machineData.setCompany(machineNode.get("Company").textValue());}
    			if (machineNode.has("Fleet")) {machineData.setFleet(machineNode.get("Fleet").textValue());}
    			if (machineNode.has("FleetOwner")) {machineData.setFleetOwner(machineNode.get("FleetOwner").textValue());}
    			if (machineNode.has("EquipmentID")) {machineData.setEquipmentID(machineNode.get("EquipmentID").textValue());}
    			if (machineNode.has("EquipmentSN")) {machineData.setEquipmentSerialNumber(machineNode.get("EquipmentSN").textValue());}
    			if (machineNode.has("Make")) {machineData.setMake(machineNode.get("Make").textValue());}
    			if (machineNode.has("ModelType")) {machineData.setModelType(machineNode.get("ModelType").textValue());}
    			if (machineNode.has("ModelNumber")) {machineData.setModelNumber(machineNode.get("ModelNumber").textValue());}
    			if (machineNode.has("OperatingHours")) {machineData.setOperatingHours(machineNode.get("OperatingHours").intValue());}
    			if (machineNode.has("LastReported")) {machineData.setLastReported(getLastReportedDate(machineNode.get("LastReported").longValue()));}
    			if (machineNode.has("ConnectionProtocol")) {machineData.setConnectionProtocol(machineNode.get("ConnectionProtocol").textValue());}
    			if (machineNode.has("TerminalType")) {machineData.setTerminalType(machineNode.get("TerminalType").textValue());}
    			if (machineNode.has("TerminalNumber")) {machineData.setTerminalNumber(machineNode.get("TerminalNumber").textValue());}
    			if (machineNode.has("HubName")) {machineData.setHub(machineNode.get("HubName").textValue());}
    			// Switched from MachEnergState to ignition
    			if (machineNode.has("ignition")) 
    			{
    				int ignition = machineNode.get("ignition").intValue();
    				if (ignition == 0){machineData.setIgnitionStatus(false);} else {machineData.setIgnitionStatus(true);}
    			}
    			if (machineNode.has("fuel_levelConverted")) {machineData.setFuelLevel(machineNode.get("fuel_levelConverted").textValue());}
    			if (machineNode.has("StateOfCharge")) {machineData.setStateOfCharge(machineNode.get("StateOfCharge").textValue());}
    			// Switched from ActiveAlarm to DTC_Active
    			if (machineNode.has("DTC_Active")) 
    			{
    				int activeAlarm = machineNode.get("DTC_Active").intValue();
    				if (activeAlarm == 0){machineData.setActiveAlarm(false);} else {machineData.setActiveAlarm(true);}
    			}
    			if (machineNode.has("name")) {machineData.setName(machineNode.get("name").textValue());}
    			if (machineNode.has("description")) {machineData.setDescription(machineNode.get("description").textValue());}
    			if (machineNode.has("SiteNetwork")) {machineData.setSiteNetwork(machineNode.get("SiteNetwork").textValue());}
    			if (machineNode.has("PlatformHeightLimit")) {machineData.setPlatformHeightLimit(machineNode.get("PlatformHeightLimit").intValue());} 
    			if (machineNode.has("CurrentPlatformHeight")) {machineData.setCurrentPlatformHeight(machineNode.get("CurrentPlatformHeight").intValue());}
    			
    			if (machineNode.has("tags")) {
    				List<ModelTag> tags = new ArrayList<ModelTag>();
    				ArrayNode tagsArray = (ArrayNode) machineNode.get("tags");
    				if (tagsArray.isArray())
    		    	{
    		    		for (final JsonNode tagNode : tagsArray) 
    		    		{
    		    			ModelTag tag = new ModelTag();
    		    			if (tagNode.has("vocabulary")) {tag.setVocabulary(tagNode.get("vocabulary").textValue());}
    		    			if (tagNode.has("vocabularyTerm")) {tag.setVocabularyTerm(tagNode.get("vocabularyTerm").textValue());}
    		    			tags.add(tag);
    		    		}
    		    	}
    				machineData.setModelTags(tags);
    			}
    			if (machineNode.has("location")) {
    				JsonNode locationNode = machineNode.get("location");
    				Location location = new Location();
    				if (locationNode.has("latitude")) {location.setLatitude(locationNode.get("latitude").decimalValue());}
    				if (locationNode.has("longitude")) {location.setLongitude(locationNode.get("longitude").decimalValue());}
    				if (locationNode.has("elevation")) {location.setElevation(locationNode.get("elevation").decimalValue());}
    				machineData.setLocation(location);
    			}
    			if (machineNode.has("Envelope_Heat_Map")) {
    				JsonNode heatMapNode = machineNode.get("Envelope_Heat_Map");
    				EnvelopeHeatMap envelopeHeatMap = new EnvelopeHeatMap();
    				if (heatMapNode.has("PlatformHeightZone1Percent")) {envelopeHeatMap.setPlatformHeightZone1Percent(heatMapNode.get("PlatformHeightZone1Percent").intValue());}
    				if (heatMapNode.has("PlatformHeightZone2Percent")) {envelopeHeatMap.setPlatformHeightZone2Percent(heatMapNode.get("PlatformHeightZone2Percent").intValue());}
    				if (heatMapNode.has("PlatformHeightZone3Percent")) {envelopeHeatMap.setPlatformHeightZone3Percent(heatMapNode.get("PlatformHeightZone3Percent").intValue());}
    				if (heatMapNode.has("PlatformHeightZone4Percent")) {envelopeHeatMap.setPlatformHeightZone4Percent(heatMapNode.get("PlatformHeightZone4Percent").intValue());}
    				if (heatMapNode.has("PlatformHeightZone5Percent")) {envelopeHeatMap.setPlatformHeightZone5Percent(heatMapNode.get("PlatformHeightZone5Percent").intValue());}
    				if (heatMapNode.has("PlatformHeightZone6Percent")) {envelopeHeatMap.setPlatformHeightZone6Percent(heatMapNode.get("PlatformHeightZone6Percent").intValue());}
    				if (heatMapNode.has("PlatformHeightZone7Percent")) {envelopeHeatMap.setPlatformHeightZone7Percent(heatMapNode.get("PlatformHeightZone7Percent").intValue());}
    				machineData.setEnvelopeHeatMap(envelopeHeatMap);
    			}
    			
    			
    			response.setMachineData(machineData);
    	    }
    	}		
    	LOG.info("END GetMachineDetailsDeserializer");
        return response;
	}

	
	private String getLastReportedDate(long unixTimestamp)
	{
		// convert seconds to milliseconds
		Date date = new java.util.Date(unixTimestamp); //*1000L 
		// the format of date
		SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss z"); 
		sdf.setTimeZone(java.util.TimeZone.getTimeZone("GMT-5")); // Eastern
		return sdf.format(date);
	}
	
}
