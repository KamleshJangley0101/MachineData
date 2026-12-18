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
import com.jlg.machine.dto.DataTableRow;
import com.jlg.machine.dto.GetTableQueryResponse;


/**
 * @author jhines
 *
 */
public class GetTableQueryResponseDeserializer extends StdDeserializer<GetTableQueryResponse> {

	private static Logger LOG = LoggerFactory.getLogger(GetTableQueryResponseDeserializer.class);
	private static final long serialVersionUID = 1L;
	//private static final String EQUIPMENT = "equipment";
	
	protected GetTableQueryResponseDeserializer(Class<?> vc) {
		super(vc);
	}
	
	public GetTableQueryResponseDeserializer() {
		this(null);
	}

	@Override
	public GetTableQueryResponse deserialize(JsonParser jp, DeserializationContext ctxt)
			throws IOException, JsonProcessingException 
	{
		LOG.info("START GetMachineDetailsDeserializer");
		JsonNode node = jp.getCodec().readTree(jp);
		GetTableQueryResponse response = new GetTableQueryResponse();
		List<DataTableRow> tableRows = new ArrayList<DataTableRow>();
		ArrayNode rows = (ArrayNode) node.get("rows");
	
		if (rows.isArray())
    	{
    		for (final JsonNode tableRowNode : rows) 
    		{
    			
    			DataTableRow tableRow = new DataTableRow();    			
    			if (tableRowNode.has("OLE_ID")) {tableRow.setOleId(tableRowNode.get("OLE_ID").intValue());}
    			if (tableRowNode.has("OLE_DETAILS_ID")) {tableRow.setOleDetailId(tableRowNode.get("OLE_DETAILS_ID").intValue());}
    			if (tableRowNode.has("LABEL")) {tableRow.setLabel(tableRowNode.get("LABEL").textValue());}
    			if (tableRowNode.has("VALUE")) {tableRow.setValue(tableRowNode.get("VALUE").textValue());}
    			tableRows.add(tableRow);
    	    }
    	}
		response.setTableRows(tableRows);
		
    	LOG.info("END GetMachineDetailsDeserializer");
        return response;
	}
}
