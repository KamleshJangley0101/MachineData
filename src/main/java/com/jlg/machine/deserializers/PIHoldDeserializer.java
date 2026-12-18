package com.jlg.machine.deserializers;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.jlg.inspection.dto.ReleasePIHoldResponse;

public class PIHoldDeserializer extends StdDeserializer<ReleasePIHoldResponse> {
	
	private static final long serialVersionUID = 4714714646892941813L;
	private static Logger LOG = LoggerFactory.getLogger(PIHoldDeserializer.class);
	
	protected PIHoldDeserializer(Class<?> vc) {
		super(vc);
	}
	
	public PIHoldDeserializer() {
		this(null);
	}

	@Override
	public ReleasePIHoldResponse deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException, JsonProcessingException 
	{
		LOG.info("START PIHoldDeserializer");
		JsonNode node = jp.getCodec().readTree(jp);
		ReleasePIHoldResponse holdResponse = new ReleasePIHoldResponse();
		boolean hasErrors = node.get("System-Link").get("Response").get("hasErrors").asBoolean();		
		holdResponse.setSessionId(node.get("System-Link").get("Response").get("sessionHandle").textValue());
		
		if (hasErrors)
		{
			holdResponse.setHoldReleased(false);
			if (node.get("System-Link").get("Response").get("CreateResponse").get("Exception").isArray())
	    	{
				for (final JsonNode exceptionNode : node.get("System-Link").get("Response").get("CreateResponse").get("Exception")) 
	    		{
	    				holdResponse.setErrorTitle(exceptionNode.get("Text").textValue());
	    				holdResponse.setErrorDescription(exceptionNode.get("Message").get("Text").textValue());	    			
	    	    }
	    	}
			else
			{
				if (node.get("System-Link").get("Response").get("CreateResponse").get("Exception").get("Message").isArray())
		    	{
		    		for (final JsonNode messageNode : node.get("System-Link").get("Response").get("CreateResponse").get("Exception").get("Message")) 
		    		{
		    			if (messageNode.has("DetailedText")) 
		    			{
		    				holdResponse.setErrorTitle(messageNode.get("Text").textValue());
		    				holdResponse.setErrorDescription(messageNode.get("DetailedText").textValue());
		    			}	    			
		    	    }
		    	}
			}			
		}
		else
		{
			holdResponse.setHoldReleased(true);
		}
    	LOG.info("END PIHoldDeserializer");
        return holdResponse;
	}
}
