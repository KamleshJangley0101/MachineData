/**
 *
 */
package com.jlg.machine.services;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeoutException;

import javax.net.ssl.SSLException;

import org.apache.commons.lang3.StringUtils;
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
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jlg.machine.dto.ChargerIndRequest;
import com.jlg.machine.dto.ClearskySN;
import com.jlg.machine.dto.ConnectionModeRequest;
import com.jlg.machine.dto.DigitalAccessControlRequest;
import com.jlg.machine.dto.GenericMachineResponseVO;
import com.jlg.machine.dto.MachineFeatureConfigRequest;
import com.jlg.machine.dto.GetMachineSNsResponse;
import com.jlg.machine.exceptions.ApimServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import com.jlg.machine.util.EmailUtilCore;
import com.jlg.machine.exceptions.ErrorResponse;
import com.jlg.machine.exceptions.ErrorCauses;
import com.jlg.machine.exceptions.InternalServiceException;
import com.jlg.machine.exceptions.InternalServiceTimeoutException;

import io.netty.channel.ChannelOption;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import jakarta.annotation.PostConstruct;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;


/**
 * @author jhines
 */
@Service
public class MachineDataService extends BaseService {

  private static final Logger LOG = LoggerFactory.getLogger(MachineDataService.class);
  private static WebClient webClient;
  @Autowired
  private EmailUtilCore emailUtil;
  private static final String MACHINES_JSON_REQUEST_FRAGMENT = "{\r\n"
  		+ "    \"cns\": [\r\n"
  		+ "        \"%s\"\r\n"
  		+ "    ],\r\n"
  		+ "    \"expect\": \"MX_DATA\",\r\n"
  		+ "    \"columns\": [\r\n"
  		+ "        \"sn\", \"eid\"\r\n"
  		+ "    ],\r\n"
  		+ "    \"filters\": [\r\n"
  		+ "        {\r\n"
  		+ "            \"column\": \"csDev\",\r\n"
  		+ "            \"filterType\": \"IN_CS\",\r\n"
  		+ "            \"values\": [\r\n"
  		+ "                1\r\n"
  		+ "            ]\r\n"
  		+ "        }\r\n"
  		+ "    ]\r\n"
  		+ "}";

  /**
   * This method calls ADX to get machines by Customer numbers.
   *
   * @return GenericMachineResponseVO carrying the downstream body and status
   * @throws JSONException
   */
  public GenericMachineResponseVO getMachineCountByCustomerFromQAPI(String customerNumber) {
    LOG.info("Start - getMachineCountByCustomerFromQAPI.");
    var uri = aksConfig.getQapiUri() + "/ole/api/v1/counts?cns=" + customerNumber;
    try {
      traceRequest(
          aksConfig.getServiceBaseUri() + aksConfig.getQapiUri() + "/ole/api/v1/counts?cns="
              + customerNumber, "GET", "");
      ResponseEntity<String> response = webClient.get().uri(uri)
          .header("appKey", aksConfig.getQapiAppKey()).retrieve()
          // Pass the downstream status through instead of treating non-200 as a success:
          .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
          .toEntity(String.class).timeout(Duration.ofSeconds(serviceTimeout))
          .onErrorMap(TimeoutException.class, ex -> new InternalServiceTimeoutException(
              String.format("Downstream timed out for URI: %s. %s", uri, ex.getMessage()))).block();
      Objects.requireNonNull(response);
      traceResponse(response.getStatusCode().value(), response.getStatusCode().toString(),
          response.getBody());
      LOG.info("End - getMachineCountByCustomerFromQAPI - status {}", response.getStatusCode());
      return toResponseVO(response, uri);
    } catch (InternalServiceTimeoutException iste) {
      LOG.error("Service Timeout Error throw exception", iste);
      throw iste;
    } catch (InternalServiceException ise) {
      throw ise;
    } catch (Exception ioe) {
      LOG.error("Service Error throw exception: {} URI: {}", ioe, uri);
      throw toInternalServiceException(ioe, uri);
    }
  }

  public List<ClearskySN> getMachineSerialNumbersByCustomer(String customerNumber)
	{
		LOG.info("Start - getMachineSerialNumbersByCustomer.");
		var uri = aksConfig.getQapiUri() + "/ole/api/v1/machines";
		ObjectMapper objectMapper = new ObjectMapper();

		try {
			String requestBody = String.format(MACHINES_JSON_REQUEST_FRAGMENT, customerNumber);
			traceRequest(aksConfig.getServiceBaseUri() + aksConfig.getQapiUri() + "/ole/api/v1/machines", "POST", requestBody);

			ResponseEntity<String> response = webClient.post()
					.uri(uri)
					.header("appKey", aksConfig.getQapiAppKey())
					.body(Mono.just(requestBody), String.class)
					.retrieve()
					.onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
					.toEntity(String.class)
					.timeout(Duration.ofSeconds(serviceTimeout))
					.onErrorMap(TimeoutException.class, ex -> new InternalServiceTimeoutException(
    		  				String.format("Downstream timed out for URI: %s. %s", uri, ex.getMessage())))
					.block();

			Objects.requireNonNull(response);
			traceResponse(response.getStatusCode().value(), response.getStatusCode().toString(),
					response.getBody());

			// Never attempt to deserialize an error payload as a success payload.
			if (!response.getStatusCode().is2xxSuccessful()) {
				throw new InternalServiceException(
						String.format("Downstream returned %s for URI: %s", response.getStatusCode(), uri),
						response.getStatusCode());
			}

			GetMachineSNsResponse snResponse = objectMapper.readValue(response.getBody(), GetMachineSNsResponse.class);
			LOG.info("End - getMachineSerialNumbersByCustomer");
			return snResponse.getMachines();

		} catch (InternalServiceTimeoutException iste) {
		      LOG.error("Service Timeout Error throw exception", iste);
		      throw iste;
		} catch (InternalServiceException ise) {
		      LOG.error("Service Error throw exception: {} URI: {}", ise, uri);
		      throw ise;
		} catch (Exception ioe) {
		      LOG.error("Service Error throw exception: {} URI: {}", ioe, uri);
		      throw toInternalServiceException(ioe, uri);
		}
	}

  /**
   * This method calls ADX to get legend information.
   *
   * @return GenericMachineResponseVO carrying the downstream body and status
   * @throws JSONException
   */
  public GenericMachineResponseVO getLegendFromQAPI(String[] cns) {
    LOG.info("Start - getLegendFromQAPI.");

    String delimiter = "";

    StringBuilder qapiRequest = new StringBuilder("/ole/api/v1/legend?cns=");
    for (String cn : cns) {
      qapiRequest.append(delimiter).append(cn);
      delimiter = ",";
    }

    var uri = aksConfig.getQapiUri() + qapiRequest;
    try {
      traceRequest(aksConfig.getServiceBaseUri() + aksConfig.getQapiUri() + qapiRequest, "GET", "");
      ResponseEntity<String> response = webClient.get().uri(uri)
          .header("appKey", aksConfig.getQapiAppKey()).retrieve()
          .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
          .toEntity(String.class).timeout(Duration.ofSeconds(serviceTimeout))
          .onErrorMap(TimeoutException.class, ex -> new InternalServiceTimeoutException(
              String.format("Downstream timed out for URI: %s. %s", uri, ex.getMessage()))).block();
      Objects.requireNonNull(response);
      traceResponse(response.getStatusCode().value(), response.getStatusCode().toString(),
          response.getBody());
      LOG.info("End - getLegendFromQAPI - status {}", response.getStatusCode());
      return toResponseVO(response, uri);
    } catch (InternalServiceTimeoutException iste) {
      LOG.error("Service Timeout Error throw exception", iste);
      throw iste;
    } catch (InternalServiceException ise) {
      throw ise;
    } catch (Exception ioe) {
      LOG.error("Service Error throw exception: {} URI: {}", ioe, uri);
      throw toInternalServiceException(ioe, uri);
    }
  }

  /**
   * This method calls QAPI to get equipment events.
   *
   * @return GenericMachineResponseVO carrying the downstream body and status
   * @throws JSONException
   */
  public GenericMachineResponseVO getEquipmentEventsApim(String requestQuery, String jlgForwardHeaders,
      Map<String, String> headers) {
    LOG.info("Start - getEquipmentEvents.");
    StringBuilder qapiRequest = new StringBuilder("/lccapi/api/v1/equipmentData/v4/Pro?");
    qapiRequest.append(requestQuery);
    var uri = aksConfig.getQapiUri() + qapiRequest;
    ResponseEntity<String> response;
    try {
      traceRequest(aksConfig.getServiceBaseUri() + uri, "GET", "");
      if (StringUtils.isBlank(jlgForwardHeaders)) {
        response = webClient.get().uri(uri).header("appKey", aksConfig.getQapiAppKey())
            .retrieve().onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
            .toEntity(String.class).timeout(Duration.ofSeconds(serviceTimeout)).block();
      } else {
        // Adding JLG Forwarded Headers
        response = webClient.get().uri(uri)
            .header("appKey", aksConfig.getQapiAppKey())
            .headers(h -> h.addAll(returnJLGHeaders(jlgForwardHeaders, headers))).retrieve()
            .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
            .toEntity(String.class).timeout(Duration.ofSeconds(serviceTimeout)).block();
      }

      Objects.requireNonNull(response);
      traceResponse(response.getStatusCode().value(), response.getStatusCode().toString(),
          response.getBody());
      LOG.info("End - getEquipmentEvents - status {}", response.getStatusCode());
      return toApimResponseVO(response, uri);

    } catch (ApimServiceException ase) {
      throw ase;
    } catch (Exception e) {
      LOG.error("APIM Service Error throw exception: {} URI: {}", e, uri);
      throw toApimServiceException(e, uri);
    }
  }


  /**
   * This method calls GateKeeper for external Interlock.
   *
   * @return String
   * @throws JSONException
   */

  public GenericMachineResponseVO externalValidate(String jsonBodyRequest) {
    LOG.info("Start - externalValidate.");
    String responseJson = "";
    HttpStatusCode returnStatus = null;
    var uri = aksConfig.getCertmgrUri() + "/api/v1/ext/validate";
    try {
      traceRequest(
          aksConfig.getServiceBaseUri() + aksConfig.getCertmgrUri() + "/api/v1/ext/validate",
          "POST", jsonBodyRequest);
      ResponseEntity<String> response = webClient.post().uri(uri)
          .header("appKey", aksConfig.getCertmgrAppKey())
          .body(Mono.just(jsonBodyRequest), String.class).retrieve()
          // Don't treat 4XX responses as errors:
          .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
          .toEntity(String.class).timeout(Duration.ofSeconds(serviceTimeout))
          .onErrorMap(TimeoutException.class, ex -> new InternalServiceTimeoutException(
              String.format("Downstream timed out for URI: %s. %s", uri, ex.getMessage()))).block();
      Objects.requireNonNull(response);
      responseJson = response.getBody();
      // Propagate the real downstream status for 2xx/4xx. A downstream 5xx is converted into an
      // InternalServiceException so the client receives our generic error, never CertMgr's body.
      returnStatus = response.getStatusCode();
      traceResponse(Objects.requireNonNull(returnStatus).value(), returnStatus.toString(),
          responseJson);
      LOG.info("End - externalValidate");
      return toResponseVO(response, uri);
    } catch (InternalServiceTimeoutException iste) {
      LOG.error("Service Timeout Error throw exception", iste);
      throw iste;
    } catch (InternalServiceException ise) {
      throw ise;
    } catch (Exception ioe) {
      LOG.error("Service Error throw exception: {} URI: {}", ioe, uri);
      throw toInternalServiceException(ioe, uri);
    }
  }

  public GenericMachineResponseVO exeWebClientRequestPost(String jsonBodyRequest, String path,
      String appKey) {
    LOG.info("Start - exeWebClientRequestPost.");
    String responseJson = "";
    HttpStatusCode returnStatus = null;
    try {
      traceRequest(aksConfig.getServiceBaseUri() + path, "POST", jsonBodyRequest);
      ResponseEntity<String> response = webClient.post().uri(path).header("appKey", appKey)
          .body(Mono.just(jsonBodyRequest), String.class).retrieve()
          // Don't treat 4XX responses as errors:
          .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
          .toEntity(String.class).timeout(Duration.ofSeconds(serviceTimeout))
          .onErrorMap(TimeoutException.class, ex -> new InternalServiceTimeoutException(
              String.format("Downstream timed out for URI: %s. %s", path, ex.getMessage()))).block();
      Objects.requireNonNull(response);
      responseJson = response.getBody();
      // Propagate the real downstream status for 2xx/4xx. A downstream 5xx is converted into an
      // InternalServiceException so the client receives our generic error, never the raw body.
      returnStatus = response.getStatusCode();
      traceResponse(Objects.requireNonNull(returnStatus).value(), returnStatus.toString(),
          responseJson);
      LOG.info("End - exeWebClientRequestPost");
      return toResponseVO(response, path);
    } catch (InternalServiceTimeoutException iste) {
      LOG.error("Service Timeout Error throw exception", iste);
      throw iste;
    } catch (InternalServiceException ise) {
      throw ise;
    } catch (Exception ioe) {
      LOG.error("Service Error throw exception: {} URI: {}", ioe, path);
      throw toInternalServiceException(ioe, path);
    }
  }

  public GenericMachineResponseVO getConnectionModeEstimate(ConnectionModeRequest request) {
    LOG.info("Start - getConnectionModeEstimate");
    String jsonBodyRequest;
    try {
      jsonBodyRequest = new ObjectMapper().writeValueAsString(request);
    } catch (JsonProcessingException e) {
      LOG.error("Failed to serialize ConnectionModeRequest to JSON", e);
      throw new InternalServiceException(e.getMessage());
    }
    GenericMachineResponseVO response = exeWebClientRequestPost(jsonBodyRequest,
        aksConfig.getCommanderUri() + aksConfig.getConnectionEstUri(), aksConfig.getClusterAppKey());
    LOG.info("End - getConnectionModeEstimate");
    return response;
  }

  public GenericMachineResponseVO getDigitalAccessControlRequest(DigitalAccessControlRequest request) {
    LOG.info("Start - getDigitalAccessControlRequest");
    String jsonBodyRequest;
    try {
      jsonBodyRequest = new ObjectMapper().writeValueAsString(request);
    } catch (JsonProcessingException e) {
      LOG.error("Failed to serialize DigitalAccessControlRequest to JSON", e);
      throw new InternalServiceException(e.getMessage());
    }
    GenericMachineResponseVO response = exeWebClientRequestPost(jsonBodyRequest,
        aksConfig.getCommanderUri() + aksConfig.getDacRequestUri(), aksConfig.getClusterAppKey());
    LOG.info("End - getDigitalAccessControlRequest");
    return response;
  }

  public GenericMachineResponseVO getChargerIndRequest(ChargerIndRequest request) {
    LOG.info("Start - getChargerIndRequest");
    String jsonBodyRequest;
    try {
      jsonBodyRequest = new ObjectMapper().writeValueAsString(request);
    } catch (JsonProcessingException e) {
      LOG.error("Failed to serialize ChargerIndRequest to JSON", e);
      throw new InternalServiceException(e.getMessage());
    }
    GenericMachineResponseVO response = exeWebClientRequestPost(jsonBodyRequest,
        aksConfig.getCommanderUri() + aksConfig.getChargerIndRequestUri(), aksConfig.getClusterAppKey());
    LOG.info("End - getChargerIndRequest");
    return response;
  }

  public GenericMachineResponseVO getMachineFeatureConfiguration(MachineFeatureConfigRequest request) {
    LOG.info("Start - getMachineFeatureConfiguration");
    String jsonBodyRequest;
    try {
      jsonBodyRequest = new ObjectMapper().writeValueAsString(request);
    } catch (JsonProcessingException e) {
      LOG.error("Failed to serialize MachineFeatureConfigRequest to JSON", e);
      throw new InternalServiceException(e.getMessage());
    }
    GenericMachineResponseVO response = exeWebClientRequestPost(jsonBodyRequest,
        aksConfig.getCommanderUri() + aksConfig.getMachineConfigUri(), aksConfig.getClusterAppKey());
    LOG.info("End - getMachineFeatureConfiguration");
    return response;
  }

  /**
   * This method calls QAPI to get current ISO data format.
   *
   * @return String
   * @throws JSONException
   */
  public GenericMachineResponseVO getIsoCurrentApim(String requestQuery, String jlgForwardHeaders,
      Map<String, String> headers) {
    LOG.info("Start - getIsoCurrent.");

    StringBuilder qapiRequest = new StringBuilder("/iso/api/v1/current?");
    qapiRequest.append(requestQuery);
    var uri = aksConfig.getQapiUri() + qapiRequest;
    ResponseEntity<String> responseEntityStr = null;
    try {
      traceRequest(aksConfig.getServiceBaseUri() + aksConfig.getQapiUri() + qapiRequest, "GET", "");

      if (StringUtils.isBlank(jlgForwardHeaders)) {
        responseEntityStr = webClient.get().uri(uri).header("appKey", aksConfig.getQapiAppKey())
            .retrieve().onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
            .toEntity(String.class).timeout(Duration.ofSeconds(serviceTimeout)).block();

        Objects.requireNonNull(responseEntityStr);
        traceResponse(responseEntityStr.getStatusCode().value(),
            responseEntityStr.getStatusCode().toString(), responseEntityStr.getBody());
        LOG.info("End - getIsoCurrent - status {}", responseEntityStr.getStatusCode());

        return toApimResponseVO(responseEntityStr, uri);
      } else {
        // Called by APIM
        responseEntityStr = webClient.get().uri(uri)
            .header("appKey", aksConfig.getQapiAppKey())
            .headers(h -> h.addAll(returnJLGHeaders(jlgForwardHeaders, headers))).retrieve()
            .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
            .toEntity(String.class).timeout(Duration.ofSeconds(serviceTimeout)).block();

        Objects.requireNonNull(responseEntityStr);
        traceResponse(responseEntityStr.getStatusCode().value(),
            responseEntityStr.getStatusCode().toString(), responseEntityStr.getBody());
        LOG.info("End - getIsoCurrent - status {}", responseEntityStr.getStatusCode());

        return toApimResponseVO(responseEntityStr, uri);
      }
    } catch (ApimServiceException ase) {
      throw ase;
    } catch (Exception e) {
      LOG.error("APIM Service Error throw exception: {} URI: {}", e, uri);
      throw toApimServiceException(e, uri);
    }
  }

  /**
   * Wraps a downstream response, converting any 5xx into an {@link InternalServiceException} so
   * that the caller never receives the downstream error body. A downstream server error is our
   * problem to report, not a payload to hand back verbatim.
   */
  private GenericMachineResponseVO toResponseVO(ResponseEntity<String> response, String uri) {
    // Non-APIM endpoints pass the downstream status and body through unedited.
    logNonSuccess(response, uri);
    if (response.getStatusCode().is5xxServerError()) {
      sendDownstreamErrorEmail(
          String.format("Downstream returned %s for URI: %s", response.getStatusCode(), uri));
    }
    return new GenericMachineResponseVO(response.getBody(), response.getStatusCode());
  }

  /**
   * Sends the same error alert email the exception handler used to send for downstream 5xx.
   * Email failures are logged and never affect the response returned to the caller.
   */
  private void sendDownstreamErrorEmail(String message) {
    try {
      String errorId = UUID.randomUUID().toString().replace("-", "");
      List<ErrorCauses> errorCauses = new ArrayList<>();
      errorCauses.add(new ErrorCauses(message));
      emailUtil.sendEmail(new ErrorResponse(errorId, "Internal Machine Data Exception Thrown", "",
          errorId, errorCauses, "Machine Data Service"));
    } catch (Exception e) {
      LOG.error("Failed to send downstream error email: {}", e.getMessage());
    }
  }

  /**
   * Logs every non-2xx downstream response with its status and URI for troubleshooting.
   */
  private void logNonSuccess(ResponseEntity<String> response, String uri) {
    if (!response.getStatusCode().is2xxSuccessful()) {
      LOG.error("Downstream returned {} for URI: {}. Body : {}", response.getStatusCode(), uri,
          response.getBody());
    }
  }

  /**
   * APIM-facing response wrapper. Only the customer-facing APIM endpoints replace a downstream
   * 5xx with the generic APIM error response.
   */
  private GenericMachineResponseVO toApimResponseVO(ResponseEntity<String> response, String uri) {
    logNonSuccess(response, uri);
    if (response.getStatusCode().is5xxServerError()) {
      throw new ApimServiceException(
          String.format("Downstream returned %s for URI: %s", response.getStatusCode(), uri),
          response.getStatusCode());
    }
    return new GenericMachineResponseVO(response.getBody(), response.getStatusCode());
  }

  /**
   * Preserves the downstream HTTP status when WebClient raised an error for a non-2xx response,
   * so the exception handler can surface it instead of a blanket 500.
   */
  private InternalServiceException toInternalServiceException(Exception ex, String uri) {    if (ex instanceof WebClientResponseException wcre) {
      return new InternalServiceException(
          String.format("Downstream returned %s for URI: %s. %s", wcre.getStatusCode(), uri, wcre.getMessage()), wcre.getStatusCode());
    }
    return new InternalServiceException(String.format("Downstream call failed for URI: %s. %s", uri, ex.getMessage()));
  }

  /**
   * APIM-facing equivalent of {@link #toInternalServiceException(Exception, String)}.
   */
  private ApimServiceException toApimServiceException(Exception ex, String uri) {
    if (ex instanceof WebClientResponseException wcre) {
      return new ApimServiceException(
          String.format("Downstream returned %s for URI: %s. %s", wcre.getStatusCode(), uri,
              wcre.getMessage()), wcre.getStatusCode());
    }
    return new ApimServiceException(
        String.format("Downstream call failed for URI: %s. %s", uri, ex.getMessage()));
  }

  @PostConstruct
  private void getWebClient() throws SSLException {
    LOG.info("Creating WebClient");
    SslContext context = SslContextBuilder.forClient()
        .trustManager(InsecureTrustManagerFactory.INSTANCE).build();

    ConnectionProvider provider = ConnectionProvider.builder("pool")
    							.maxIdleTime(Duration.ofSeconds(30))
    							.maxLifeTime(Duration.ofMinutes(5))
    							.lifo()
    							.evictInBackground(Duration.ofSeconds(30))
    							.maxConnections(300)
    							.pendingAcquireMaxCount(600)
    							.build();

    HttpClient httpClient = HttpClient.create(provider).secure(t -> t.sslContext(context))
        .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 120000);

    webClient = WebClient.builder().baseUrl(aksConfig.getServiceBaseUri())
        .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
        .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
        .clientConnector(new ReactorClientHttpConnector(httpClient))
        .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(64 * 1024 * 1024)).build();
  }

  @SuppressWarnings("unused")
private WebClient getWebClientMock() throws SSLException {
    LOG.info("Creating WebClient");
    HttpClient httpClient = HttpClient.create();

    WebClient client = WebClient.builder().baseUrl("http://localhost:8080/machine/api/v1/")
        .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
        .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
        .clientConnector(new ReactorClientHttpConnector(httpClient))
        .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(64 * 1024 * 1024)).build();
    return client;
  }

  private HttpHeaders returnJLGHeaders(String jlgForwardHeaders, Map<String, String> headers) {
    HttpHeaders httpHeaders = new HttpHeaders();
    String[] jlgHeaders = jlgForwardHeaders.split(",");
    for (String header : jlgHeaders) {
      httpHeaders.add(header, headers.get(header.toLowerCase()));
    }
    return httpHeaders;
  }

  /*
   * This method calls GateKeeper to verify SIM.
   *
   * @return		String
   * @throws JSONException
   */
	/*
	public String verifySIM(String iccid)
	{
		LOG.info("Start - verifySIM.");
		String responseJson = "";
	
			try {				
				HttpEntity <String> httpEntity = new HttpEntity <String> (getCertMgrHttpHeader());
				StringBuilder certMgrRequest = new StringBuilder(getCertMgrUri()+"/api/v1/ext/verify?iccid="+iccid);
				
				LOG.info(String.format("certMgrRequest = %s", certMgrRequest.toString()));				
				responseJson = restClient.createCertMgrRestTemplate().exchange(certMgrRequest.toString(), HttpMethod.GET, httpEntity, String.class).getBody();
				//final ObjectNode node = new ObjectMapper().readValue(responseJson, ObjectNode.class);
				// statuses may be "active" or "active-test" or "cancelled"
				// So maybe we just send back response as String JSON and don't touch it??
				///// *****
				if (node.has("status")) {
					String status = node.get("status").asText();
					if ("400".equals(status) || "404".equals(status)) {
						String errorDetails = node.get("title").asText();
						throw new BadRequestException(errorDetails);
					}								  
				}
				** ////
				LOG.info("responseJson- " + responseJson);
				LOG.info("End - verifySIM");	    
			} catch (IOException e) {
				LOG.error("Service Error throw exception", e);
	    		e.printStackTrace();
	    	 	throw new InternalServiceException(e.getMessage());
			}
		
		return new GenericMachineResponseVO(responseJson, returnStatus);
	}
	
	private WebClient getWebClient(String baseUrl, String appKey) throws SSLException
	{
		LOG.info("Creating WebClient");			
		SslContext context = SslContextBuilder.forClient()
			    .trustManager(InsecureTrustManagerFactory.INSTANCE)
			    .build();
			                
		HttpClient httpClient = HttpClient.create().secure(t -> t.sslContext(context));
		    		
		WebClient client = WebClient.builder()
	        .baseUrl(baseUrl)
	        .defaultHeader("appKey", appKey)
	        .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
	        .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
	        .clientConnector(new ReactorClientHttpConnector(httpClient))
	        .codecs(configurer -> configurer
                    .defaultCodecs()
                    .maxInMemorySize(64 * 1024 * 1024))
	       // .filters(exchangeFilterFunctions -> {
	       //     exchangeFilterFunctions.add(logRequest());
	       //     exchangeFilterFunctions.add(logResponse());
	       // })
	        .build();
		/*
		 * .header("Authorization", "Basic " + Base64Utils
            .encodeToString((username + ":" + token).getBytes(UTF_8)))
		 */
  //return client;
  //}

}
