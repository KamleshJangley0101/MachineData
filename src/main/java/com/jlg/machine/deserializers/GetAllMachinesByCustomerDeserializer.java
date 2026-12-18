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
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.jlg.machine.dto.GetAllMachinesByCustomerResponse;
import com.jlg.machine.dto.MachineData;


/**
 * @author jhines
 *
 */
public class GetAllMachinesByCustomerDeserializer extends StdDeserializer<GetAllMachinesByCustomerResponse> {

	private static Logger LOG = LoggerFactory.getLogger(GetAllMachinesByCustomerDeserializer.class);
	private static final long serialVersionUID = 1L;
	//private static final String EQUIPMENT = "equipment";
	
	protected GetAllMachinesByCustomerDeserializer(Class<?> vc) {
		super(vc);
	}
	
	public GetAllMachinesByCustomerDeserializer() {
		this(null);
	}

	@Override
	public GetAllMachinesByCustomerResponse deserialize(JsonParser jp, DeserializationContext ctxt)
			throws IOException, JsonProcessingException 
	{
		LOG.info("START GetAllMachinesByCustomerDeserializer");
		JsonNode node = jp.getCodec().readTree(jp);
		//JsonNode thingworxNode = node.get("thingResults");
		GetAllMachinesByCustomerResponse response = new GetAllMachinesByCustomerResponse();
		List<MachineData> machines = new ArrayList<MachineData>();
		ArrayNode rows = (ArrayNode) node.get("rows"); // thingworxNode.get("rows");
		
		if (rows.isArray())
    	{
    		for (final JsonNode rowNode : rows) 
    		{
    			if (rowNode.has("thingResults"))
    			{
    				LOG.info("Found the THingResults tag");
    				JsonNode thingResults = rowNode.get("thingResults");
    				ArrayNode rowsResults = (ArrayNode) thingResults.get("rows");
    				if (rowsResults.isArray())
    		    	{
    		    		for (final JsonNode rowResultNode : rowsResults) 
    		    		{
    		    			MachineData machineData = new MachineData();
    		    			machineData.setName(rowResultNode.get("name").textValue());
    		    			machineData.setDescription(rowResultNode.get("description").textValue());    			
    		    			machines.add(machineData);
    		    		}
    		    	}	
    			}
    	    }
    	}
		
		response.setMachines(machines);
    	LOG.info("END GetAllMachinesByCustomerDeserializer");
        return response;
	}

	
}
