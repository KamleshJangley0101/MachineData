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
import com.jlg.machine.exceptions.ErrorCauses;
import com.jlg.machine.exceptions.ErrorResponse;

/**
 * @author jhines
 *
 */
public class ErrorResponseDeserializer extends StdDeserializer<ErrorResponse> {

	private static Logger LOG = LoggerFactory.getLogger(ErrorResponseDeserializer.class);
	private static final long serialVersionUID = 1L;
	
	protected ErrorResponseDeserializer(Class<?> vc) {
		super(vc);
	}
	
	public ErrorResponseDeserializer() {
		this(null);
	}

	@Override
	public ErrorResponse deserialize(JsonParser jp, DeserializationContext ctxt)
			throws IOException, JsonProcessingException 
	{
		LOG.info("START ErrorResponseDeserializer - deserialize");
		JsonNode node = jp.getCodec().readTree(jp);
		ErrorResponse errorResponse = new ErrorResponse(); 	
		errorResponse.setErrorCode(node.get("errorCode").textValue());
		
		if (node.has("errorSummary")) {errorResponse.setErrorSummary(node.get("errorSummary").textValue());}
		if (node.has("errorLink")) {errorResponse.setErrorLink(node.get("errorLink").textValue());}
		if (node.has("errorId")) {errorResponse.setErrorId(node.get("errorId").textValue());}
		if (node.has("errorCauses")) 
		{
			List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();    	
	    	if (node.get("errorCauses").isArray())
	    	{
	    		for (final JsonNode errorCausesNode : node.get("errorCauses")) 
	    		{
	    			ErrorCauses errorCause = new ErrorCauses();	    			
	    			if (errorCausesNode.has("errorSummary")) {errorCause.setErrorSummary(errorCausesNode.get("errorSummary").textValue());}
	    			errorCauses.add(errorCause);
	    	    }
	    	}
	    	errorResponse.setErrorCauses(errorCauses);
		}
    	LOG.info("END ErrorResponseDeserializer - deserialize");
        return errorResponse;
	}
}
