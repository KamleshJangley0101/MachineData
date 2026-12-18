/**
 *
 */
package com.jlg.machine.services;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.net.ssl.SSLException;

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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jlg.machine.config.ServiceConfig;
import com.jlg.machine.dto.BulkUserProfileResult;
import com.jlg.machine.dto.GetUserProfilesRequest;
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
 * This service calls the UAM Service
 */
@Service
public class UamService extends BaseService {

    private static final Logger LOG = LoggerFactory.getLogger(UamService.class);
    private static WebClient webClient;
    @Autowired ServiceConfig serviceConfig;


    public String authenticate(String username, String password) throws JsonMappingException, JsonProcessingException {
    	ObjectMapper objectMapper = new ObjectMapper();
    	JSONObject requestBody = new JSONObject();
        requestBody.put("userName", username);
        requestBody.put("password", password);
        requestBody.put("authorizeByClientId", "false");
        requestBody.put("clientId", serviceConfig.getOleClientId());
        requestBody.put("returnOAuthDetails", "true");
        
        String response = webClient.post()
		        .uri("/uam/api/v1/authenticate")                
		        .body(Mono.just(requestBody.toString()), String.class)
		        .retrieve()
		        .onStatus(status -> status.value() == 400, clientResponse -> Mono.empty())
		        .onStatus(status -> status.value() == 401, clientResponse -> Mono.empty())
		        .bodyToMono(String.class)
		        .timeout(Duration.ofSeconds(serviceTimeout))                
		        //.doOnNext(body -> LOG.info("Request Body: "+requestBody.toString()))
		        .block();
        //LOG.info("response: " + response);
        String accessToken = "";
        JsonNode rootNode = objectMapper.readTree(response);
        if(rootNode.has("oauthDetails"))
        {
        	JsonNode oauthNode = rootNode.get("oauthDetails");
            JsonNode accessTokenNode = oauthNode.get("accessToken");
            accessToken = accessTokenNode.asText();
        }
        
        return accessToken;
    }
    
    public boolean verifyToken(String accessToken) throws JsonMappingException, JsonProcessingException {   
    	ObjectMapper objectMapper = new ObjectMapper();
    	JSONObject requestBody = new JSONObject();
        requestBody.put("accessToken", accessToken);
        requestBody.put("returnUserData", "false");
        requestBody.put("returnUserGroups", "false");
        requestBody.put("clientId", serviceConfig.getOleClientId());
        boolean tokenValid = false;
              
        String response = webClient.post()
		        .uri("/uam/api/v1/security/verify/token")                
		        .body(Mono.just(requestBody.toString()), String.class)
		        .retrieve()
		        .onStatus(status -> status.value() == 401, clientResponse -> Mono.empty())
		        .bodyToMono(String.class)
		        .timeout(Duration.ofSeconds(serviceTimeout))                
		        //.doOnNext(body -> LOG.info("Request Body: "+requestBody.toString()))
		        .block();
        //LOG.info("response: " + response);
        JsonNode rootNode = objectMapper.readTree(response);
        if(rootNode.has("tokenValid"))
        {
        	tokenValid = rootNode.get("tokenValid").asBoolean();
        }
        return tokenValid;        
    }

    public List<BulkUserProfileResult> getUserProfiles(Collection<String> userIds) {
        LOG.info("Start - getUserProfiles");
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            GetUserProfilesRequest requestBody = new GetUserProfilesRequest(new ArrayList<>(userIds));
            String requestJson = objectMapper.writeValueAsString(requestBody);
            traceRequest(serviceConfig.getUamBaseUrl() + "/uam/api/v1/user/profiles", "POST", requestJson);

            String response = webClient.post()
                    .uri("/uam/api/v1/user/profiles")
                    .header(HttpHeaders.AUTHORIZATION, "Basic " + serviceConfig.getUamAppKey())
                    .body(Mono.just(requestJson), String.class)
                    .retrieve()
                    .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(serviceTimeout))
                    .block();

            List<BulkUserProfileResult> results = objectMapper.readValue(response,
                    new TypeReference<List<BulkUserProfileResult>>() {
                    });
            traceResponse(HttpStatus.OK.value(), "OK", response);
            LOG.info("End - getUserProfiles");
            return results;
        } catch (Exception e) {
            LOG.warn("getUserProfiles - failed to resolve user profiles from UAM", e);
            throw new InternalServiceException(e.getMessage());
        }
    }

    @PostConstruct
    private void getWebClient() throws SSLException {
        LOG.info("Creating WebClient");
        SslContext context = SslContextBuilder.forClient().trustManager(InsecureTrustManagerFactory.INSTANCE).build();

        ConnectionProvider provider = ConnectionProvider.builder("timeout").maxIdleTime(Duration.ofSeconds(120))
                .evictInBackground(Duration.ofSeconds(300)).build();

        HttpClient httpClient = HttpClient.create(provider).secure(t -> t.sslContext(context));
        
        webClient = WebClient.builder()
                .baseUrl(serviceConfig.getUamBaseUrl())
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
}
