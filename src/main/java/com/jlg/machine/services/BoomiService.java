package com.jlg.machine.services;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import javax.net.ssl.SSLException;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.jlg.inspection.dto.InspectionMachineAConfig;
import com.jlg.inspection.dto.ReleasePIHoldResponse;
import com.jlg.inspection.repository.InspectionMachineRepository;
import com.jlg.inspection.repository.InspectionMachineSlimView;
import com.jlg.machine.config.BoomiConfig;
import com.jlg.machine.deserializers.PIHoldDeserializer;
import com.jlg.machine.dto.BoomiErrorResponse;
import com.jlg.machine.dto.GetPDIMachineResponse;
import com.jlg.machine.dto.PDIMachine;
import com.jlg.machine.exceptions.ErrorCauses;
import com.jlg.machine.exceptions.ErrorResponse;
import com.jlg.machine.exceptions.InternalServiceException;
import com.jlg.machine.exceptions.NotFoundException;
import com.jlg.machine.exceptions.ServiceException;

import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import jakarta.annotation.PostConstruct;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;
import reactor.util.retry.Retry;


@Service
public class BoomiService extends BaseService {
	
	private static Logger LOG = LoggerFactory.getLogger(BoomiService.class);
	private static final String PDI_REQUESTOR = "mPDI";
	private static final String SHIPD = "SHIPD";
	private static final String RSHIP = "RSHIP";
	private static final String PDI_CONFIG = "Y";
	private static final String PDI_PAGE_SIZE = "100";
	private static final String PDI_PAGE = "1";
	private static WebClient webClient;
	
	
	@Autowired BoomiConfig boomiConfig;
	@Autowired InspectionMachineRepository inspectionMachineRepository;
	
	/**
	 * This method calls Boomi for getting PDI Machines.
	 *
	 * @return		String
	 * @throws IOException 
	 * @throws JsonMappingException 
	 * @throws JsonParseException 
	 * @throws JSONException 
	 */
	public GetPDIMachineResponse getAllPDIMachines(String serialNumber, String location)
	{
		LOG.info("Start - getAllPDIMachines.");

		String responseJSON = "";
		JSONObject requestBody = new JSONObject();
		ObjectMapper objectMapper = new ObjectMapper();
		GetPDIMachineResponse pdiMachineResponse = new GetPDIMachineResponse();
		try {
			requestBody.put("SerialNumber", serialNumber);
			requestBody.put("InspectWarehouseID", location);
			
			requestBody.put("Requestor", PDI_REQUESTOR);
			requestBody.put("Config", PDI_CONFIG);
			requestBody.put("PageSize", PDI_PAGE_SIZE);
			requestBody.put("Page", PDI_PAGE);
			
			traceRequest(boomiConfig.getServiceBaseUri() + "/v2/MobileQuality/GetMachines", "POST", requestBody.toString());
			responseJSON = webClient.post()
                .uri("/v2/MobileQuality/GetMachines")                
                .body(Mono.just(requestBody.toString()), String.class)
                .retrieve()
                .onStatus(
                        HttpStatus.NOT_FOUND::equals,
                	    response -> Mono.empty()
                		)
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(serviceTimeout))                
                .doOnNext(body -> LOG.info("Request Body: "+requestBody.toString()))
                .block();
			
			traceResponse(200, "OK", responseJSON);			
			pdiMachineResponse = objectMapper.readValue(responseJSON, GetPDIMachineResponse.class);
			
			LOG.info("End - getAllPDIMachines");
		} catch (JSONException | JsonProcessingException e) {
    		LOG.error("Service Error throw exception", e.getMessage());
            e.printStackTrace();
           return new GetPDIMachineResponse("Error connecting with Boomi");
		} catch (Exception ioe) {
		  ioe.printStackTrace();
	      LOG.error("Boomi Service Error throw exception: {} RequestBody: {}", ioe, requestBody.toString());	      
	      LOG.error("All machines from location {} were NOT added/updated!", location);
	      return new GetPDIMachineResponse("Error connecting with Boomi");
		}
		
		return pdiMachineResponse;
	}
	
	/**
	 * This method calls Boomi for getting PDI Machines.
	 *
	 * @return		String
	 * @throws IOException 
	 * @throws JsonMappingException 
	 * @throws JsonParseException 
	 * @throws JSONException 
	 */
	public PDIMachine getPDIMachine(String serialNumber, String location)
	{
		LOG.info("Start - getPDIMachine for serialNumber: "+serialNumber+" and location: "+ location);
		String responseJSON = "";
		JSONObject requestBody = new JSONObject();
		ObjectMapper objectMapper = new ObjectMapper();
		GetPDIMachineResponse pdiMachineResponse = new GetPDIMachineResponse();
		try {
			requestBody.put("SerialNumber", serialNumber);
			if(StringUtils.isNotBlank(location)) 
			{
				requestBody.put("InspectWarehouseID", location);
			}
			
			requestBody.put("Requestor", PDI_REQUESTOR);
			requestBody.put("Config", PDI_CONFIG);
			requestBody.put("PageSize", PDI_PAGE_SIZE);
			requestBody.put("Page", PDI_PAGE);

			responseJSON = webClient.post()
                .uri("/v2/MobileQuality/GetMachines")                
                .body(Mono.just(requestBody.toString()), String.class)
                .retrieve()
                .onStatus(
                        HttpStatus.NOT_FOUND::equals,
                	    response -> response.bodyToMono(String.class).map(body -> new NotFoundException(getErrorResponse(body)))
                		)
                .bodyToMono(String.class)
                .retryWhen(Retry.fixedDelay(2, Duration.ofSeconds(2)))
                .timeout(Duration.ofSeconds(serviceTimeout))                
                .doOnNext(body -> LOG.info("Request Body: "+requestBody.toString()))
                .block();
					
			pdiMachineResponse = objectMapper.readValue(responseJSON, GetPDIMachineResponse.class);
			LOG.info("End - getPDIMachine");
		} catch (JSONException e) {
    		LOG.error("Service Error throw exception", e.getMessage());
            e.printStackTrace();
            throw new InternalServiceException(e.getMessage());
		} catch (JsonMappingException e) {
			e.printStackTrace();
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		} catch (Exception e)
		{
			e.printStackTrace();
			LOG.error("Exception thrown when calling Boomi: " +e.getMessage());			
            throw new InternalServiceException(e.getMessage());
		}
		return pdiMachineResponse.getPdiMachineList().get(0);
	}
	
	/**
	 * This method calls Boomi for getting Machine details for aConfigurations.
	 *
	 * @return		String
	 * @throws IOException 
	 * @throws JsonMappingException 
	 * @throws JsonParseException 
	 * @throws JSONException 
	 */
	public InspectionMachineAConfig getMachineDetailsAConfiguration(String serialNumber)
	{
		LOG.info("Start - getMachineDetailsAConfiguration for serialNumber: "+serialNumber);
		JSONObject requestBody = new JSONObject();
		ObjectMapper objectMapper = new ObjectMapper();
		String responseJSON = "";
		try {
			requestBody.put("serialNumber", serialNumber);
			
			responseJSON = webClient.post()
                .uri("/ACC/Machine/MachineDetails/getMachineDetails")                
                .body(Mono.just(requestBody.toString()), String.class)
                .retrieve()
                .onStatus(
                        HttpStatus.NOT_FOUND::equals,
                	    response -> response.bodyToMono(String.class).map(body -> new NotFoundException(getErrorResponse(body)))
                		)
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(serviceTimeout))                
                .doOnNext(body -> LOG.info("Request Body: "+requestBody.toString()))
                .block();
			LOG.info("End - getMachineDetailsAConfiguration");
			return objectMapper.readValue(responseJSON, InspectionMachineAConfig.class);
		} catch (JSONException e) {
    		LOG.error("Service Error throw exception", e.getMessage());
            e.printStackTrace();
            throw new InternalServiceException(e.getMessage());
		} catch (JsonMappingException e) {
			LOG.error("Service Error throw exception", e.getMessage());
            e.printStackTrace();
            throw new InternalServiceException(e.getMessage());
		} catch (JsonProcessingException e) {
			LOG.error("Service Error throw exception", e.getMessage());
            e.printStackTrace();
            throw new InternalServiceException(e.getMessage());
		}
	}
	
	/**
	 * This method calls Boomi for releasing the PI Hold in XA.
	 *
	 * @return		String
	 * @throws JsonProcessingException 
	 * @throws IOException 
	 * @throws JsonMappingException 
	 * @throws JsonParseException 
	 * @throws JSONException 
	 */
	public ReleasePIHoldResponse releasePIHoldInXA(String serialNumber) throws JsonMappingException, JsonProcessingException
	{
		LOG.info("Start - releasePIHoldInXA for serialNumber: "+serialNumber);
		JSONObject requestBody = new JSONObject();
		ObjectMapper objectMapper = new ObjectMapper();
		String responseJSON = "";
		requestBody.put("machineSerialNumber", serialNumber);
		
		traceRequest(boomiConfig.getServiceBaseUri() + "/ClearSKY/COHold", "POST", requestBody.toString());
		responseJSON = webClient.post()
            .uri("/ClearSKY/COHold")                
            .body(Mono.just(requestBody.toString()), String.class)
            .retrieve()
            .onStatus(
                    HttpStatus.NOT_FOUND::equals,
            	    response -> response.bodyToMono(String.class).map(body -> new NotFoundException(getErrorResponse(body)))
            		)
            .bodyToMono(String.class)
            .timeout(Duration.ofSeconds(serviceTimeout))                
            .doOnNext(body -> LOG.info("Request Body: "+requestBody.toString()))
            .block();
		traceResponse(200, "OK", responseJSON);
    	SimpleModule module = new SimpleModule();
    	module.addDeserializer(ReleasePIHoldResponse.class, new PIHoldDeserializer());	    	
    	objectMapper.registerModule(module);
    	ReleasePIHoldResponse holdResponse = objectMapper.readValue(responseJSON, ReleasePIHoldResponse.class); 
    	if (!holdResponse.isHoldReleased()) 
    	{
    		LOG.info("The PI Hold was not released, checking if status is RSHIP or SHIPD to avoid throwing exception for serialNumber: "+ serialNumber);
    		// Check if the xa status is RSHIP or SHIPD, don't throw exception because the hold has already been released.
    		InspectionMachineSlimView machine = inspectionMachineRepository.getMachineDetailsSlim(serialNumber);
    		String xaMachineStatus = machine.getMachine_status();
    		if(xaMachineStatus.equals(SHIPD) || xaMachineStatus.equals(RSHIP)) { LOG.info("PI Hold attempt failed, but hold was already released for serialNumber: "+serialNumber); }
    		else 
    		{
    			throw new ServiceException("Boomi Service -- releasePIHoldInXA -- PI Hold Release was not released -- "+holdResponse.getErrorTitle()+" "+holdResponse.getErrorDescription());
    		}    		
    	}
		LOG.info("End - releasePIHoldInXA");
		return holdResponse;
	}
	

	@PostConstruct
	private void getWebClientForBoomi() throws SSLException
	{
		LOG.info("Creating WebClient for Boomi");			
		SslContext context = SslContextBuilder.forClient()
			    .trustManager(InsecureTrustManagerFactory.INSTANCE)
			    .build();

		ConnectionProvider provider = ConnectionProvider.builder("timeout").maxIdleTime(Duration.ofSeconds(120))
														.evictInBackground(Duration.ofSeconds(300)).build();

		HttpClient httpClient = HttpClient.create(provider).secure(t -> t.sslContext(context));
		    		
		webClient = WebClient.builder()
	        .baseUrl(boomiConfig.getServiceBaseUri())
	        .defaultHeader("Authorization", "Basic "+boomiConfig.getAuthKey())
	        .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
	        .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
	        .clientConnector(new ReactorClientHttpConnector(httpClient))
	        .codecs(codecs -> codecs
	                .defaultCodecs()
	                .maxInMemorySize(1000 * 1024))
	        .build();
	}
	
	 private ErrorResponse getErrorResponse(String requestBody)
	 {
		 try
		 {
		 	//Something went wrong with the transaction
			ErrorResponse errorResponse = new ErrorResponse();
			List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
			ErrorCauses errorCause = new ErrorCauses();
			ObjectMapper objectMapper = new ObjectMapper();
			BoomiErrorResponse bResponse = objectMapper.readValue(requestBody, BoomiErrorResponse.class);				
			errorCause.setErrorSummary(bResponse.getErrorDescription());
			errorCauses.add(errorCause);
			errorResponse.setErrorCauses(errorCauses);
			errorResponse.setErrorCode(bResponse.getErrorCode());
			return errorResponse;
		 } catch (JSONException | IOException  e) {
			 	LOG.error("Service Error throw exception", e.getMessage());
	            e.printStackTrace();
	            throw new InternalServiceException(e.getMessage());
		} 
	 }	
}
