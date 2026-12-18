/**
 *
 */
package com.jlg.machine.services;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import javax.net.ssl.SSLException;

import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.jlg.machine.deserializers.ATGUserDeserializer;
import com.jlg.machine.dto.GenericMachineResponseVO;
import com.jlg.machine.dto.OleUser;
import com.jlg.machine.exceptions.ATGServiceException;
import com.jlg.machine.exceptions.ErrorCauses;
import com.jlg.machine.exceptions.ErrorResponse;
import com.jlg.machine.exceptions.InternalServiceException;

import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import jakarta.annotation.PostConstruct;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

/**
 * @author jhines
 * <p>
 * This service calls the ATG Service
 */
@Service
public class AtgService extends BaseService {

    private static final String ATG_ERROR_CODE = "ATG00001";
    private static final String ATG_ERROR_CUST_NOT = "Customer number not exists in OLE";
    private static final String ATG_ERROR_USER_NOT = "Issue getting ATG User profile for user: %s";
    private static final Logger LOG = LoggerFactory.getLogger(AtgService.class);
    private static WebClient webClient;
    private static ObjectReader atgReader;
    
    public AtgService() {
        var objectMapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addDeserializer(OleUser.class, new ATGUserDeserializer());
        objectMapper.registerModule(module);
        atgReader = objectMapper.reader();
      }

    /**
     * This method calls Microsoft Virtual Earth Service to get address by GPS coordinates.
     *
     * @return String
     * @throws IOException
     * @throws JsonMappingException
     * @throws JsonParseException
     * @throws JSONException
     */
    public GenericMachineResponseVO getCustomerHierarchyByCustomerNumber(String customerNumber) {
        LOG.info("Start - getCustomerHierarchyByCustomerNumber.");
        String responseJson = "";
        HttpStatusCode returnStatus = null;
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            traceRequest(atgConfig.getServiceBaseUri() + "/users/customerHierarchy/" + customerNumber, "GET", "");
            ResponseEntity<String> response = webClient.get().uri("/users/customerHierarchy/" + customerNumber)
                    .retrieve()
                    // Don't treat 4XX responses as errors:
                    .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty()).toEntity(String.class)
                    .timeout(Duration.ofSeconds(serviceTimeout)).block();
            responseJson = Objects.requireNonNull(response).getBody();
            // Manually check and handle the relevant status codes:
            if (response.getStatusCode() != HttpStatus.OK) {
                returnStatus = HttpStatus.BAD_REQUEST;
                responseJson = objectMapper.writeValueAsString(getErrorForATG(ATG_ERROR_CUST_NOT));
            } else {
                returnStatus = HttpStatus.OK;
            }
            traceResponse(Objects.requireNonNull(returnStatus).value(), "OK", responseJson);

        } catch (Exception e) {
            LOG.error("Service Error throw exception", e.getMessage());
            e.printStackTrace();
            throw new InternalServiceException(e.getMessage());
        }

        LOG.info("End - getCustomerHierarchyByCustomerNumber");
        return new GenericMachineResponseVO(responseJson, returnStatus);

    }

    public GenericMachineResponseVO getCustomerHierarchyByCustomerNumberV2(String customerNumber) {
        LOG.info("Start - getCustomerHierarchyByCustomerNumber.");
        String responseJson = "";
        HttpStatusCode returnStatus = null;
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            traceRequest(atgConfig.getServiceBaseUri() + "/users/customerHierarchy/v2/" + customerNumber, "GET", "");
            ResponseEntity<String> response = webClient.get().uri("/users/customerHierarchy/v2/" + customerNumber)
                    .retrieve()
                    // Don't treat 4XX responses as errors:
                    .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty()).toEntity(String.class)
                    .timeout(Duration.ofSeconds(serviceTimeout)).block();
            responseJson = Objects.requireNonNull(response).getBody();
            // Manually check and handle the relevant status codes:
            if (response.getStatusCode() != HttpStatus.OK) {
                returnStatus = HttpStatus.BAD_REQUEST;
                responseJson = objectMapper.writeValueAsString(getErrorForATG(ATG_ERROR_CUST_NOT));
            } else {
                returnStatus = HttpStatus.OK;
            }
            traceResponse(Objects.requireNonNull(returnStatus).value(), "OK", responseJson);
        } catch (IOException e) {
            LOG.error("Service Error throw exception", e.getMessage());
            e.printStackTrace();
            throw new InternalServiceException(e.getMessage());
        }

        LOG.info("End - getCustomerHierarchyByCustomerNumber");
        return new GenericMachineResponseVO(responseJson, returnStatus);
        //return responseJson;

    }
    
    public OleUser getATGUserProfile(String userName) {
        LOG.info("Invoking ATG to Get Logged In User for: " + userName);
        String responseJson = "";
    	traceRequest(atgConfig.getServiceBaseUri() + "/users/" + userName, "GET", "");
    	ResponseEntity<String> response = webClient.get()
								.uri("/users/" + userName)
								.retrieve()
								// Don't treat 4XX responses as errors:
								.onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty()).toEntity(String.class)
								.timeout(Duration.ofSeconds(serviceTimeout))
								.block();
    	responseJson = Objects.requireNonNull(response).getBody();
    	// Manually check and handle the relevant status codes:
        if (response.getStatusCode() != HttpStatus.OK) {
            throw new ATGServiceException(getErrorForATG(String.format(ATG_ERROR_USER_NOT, userName)));                
        } else {
            try {
				return buildAtgUser(responseJson);
			} catch (JSONException | IOException e) {
				LOG.error("Service Error throw exception", e.getMessage());
	            e.printStackTrace();
	            throw new InternalServiceException(e.getMessage());
			}
        }
    }

    @PostConstruct
    private void getWebClient() throws SSLException {
        LOG.info("Creating WebClient");
        SslContext context = SslContextBuilder.forClient().trustManager(InsecureTrustManagerFactory.INSTANCE).build();

        ConnectionProvider provider = ConnectionProvider.builder("timeout").maxIdleTime(Duration.ofSeconds(120))
                .evictInBackground(Duration.ofSeconds(300)).build();

        HttpClient httpClient = HttpClient.create(provider).secure(t -> t.sslContext(context));

        webClient = WebClient.builder().baseUrl(atgConfig.getServiceBaseUri())
                .defaultHeader("Authorization", "Basic " + atgConfig.getAppKey())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .clientConnector(new ReactorClientHttpConnector(httpClient)).build();
    }

    private ErrorResponse getErrorForATG(String msg) {
        List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
        errorCauses.add(new ErrorCauses(msg));
        return new ErrorResponse(ATG_ERROR_CODE, "Bad Request Exception Thrown", "",
                UUID.randomUUID().toString().replace("-", ""), errorCauses, DEFAULT_SYSTEM);
    }
    
    private synchronized OleUser buildAtgUser(String response) throws JSONException, IOException {
        // The objects returned will show as oleUser, but specifically they are ATG user definitions.
        return atgReader.readValue(response, OleUser.class);
      }

}
