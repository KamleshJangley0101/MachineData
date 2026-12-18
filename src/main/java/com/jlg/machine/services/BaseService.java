/**
 * 
 */
package com.jlg.machine.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;

import com.jlg.machine.config.AKSConfig;
import com.jlg.machine.config.AtgConfig;
import com.jlg.machine.config.BoomiConfig;

import reactor.core.publisher.Mono;

/**
 * @author jhines
 *
 * This class contains objects and helpful methods for all services.
 */
@Component
public class BaseService {
	
	private static Logger LOG = LoggerFactory.getLogger(MachineDataService.class);
	
	@Autowired AKSConfig aksConfig;
	@Autowired BoomiConfig boomiConfig;
	@Autowired AtgConfig atgConfig;
	
	public static final String CONTENT_TYPE = "application/json";
	public static final String ACCEPT = "application/json";
	public static final String DEFAULT_SYSTEM = "Machine Data Service";
	
	@Value("${service.timeout}")
	public long serviceTimeout;
	
	
	public ExchangeFilterFunction logRequest() {
		return ExchangeFilterFunction.ofRequestProcessor(request -> {
			 LOG.info("Request: {} {}", request.method(), request.url());
			 request.headers()
		                .forEach((name, values) -> values.forEach(value -> { 
		                	if(name.equals("Authorization") || name.equals("appKey")) {
		                		LOG.info("Authorization = ********");
		                	}else {
		                		LOG.info("{} = {}", name, value);
		                	}
		                }));
		        return Mono.just(request);
		});
	}
	 
	public ExchangeFilterFunction logResponse() {
	        return ExchangeFilterFunction.ofResponseProcessor(clientResponse -> {
	        	LOG.info("Response status: {}", clientResponse.statusCode());
	            clientResponse.headers().asHttpHeaders().forEach((name, values) -> values.forEach(value -> LOG.info("{}={}", name, value)));
	            LOG.info("Body is {}", clientResponse.bodyToMono(String.class));
	            return Mono.just(clientResponse);
	        });
	 }
	
	public void traceRequest(String uri, String method, String requestJson) {
		LOG.info("===========================request begin================================================");
		LOG.info("URI         : {}", uri);
		LOG.info("Method      : {}", method);        
		LOG.info("Request body: {}", requestJson);
		LOG.info("==========================request end================================================");
    }
	
	 public void traceResponse(int statusCode, String statusTest, String responseJson) {    	 
		 LOG.info("============================response begin==========================================");
		 LOG.info("Status code  : {}", statusCode);
		 LOG.info("Status text  : {}", statusTest);
		 LOG.info("Response body: {}", responseJson);
		 LOG.info("=======================response end=================================================");
    }
}
