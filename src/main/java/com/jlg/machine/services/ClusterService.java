/**
 *
 */
package com.jlg.machine.services;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import javax.net.ssl.SSLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jlg.machine.config.ClusterConfig;
import com.jlg.machine.dto.ClusterGetLocalMachineRequest;
import com.jlg.machine.dto.ClusterMachine;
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
 *
 */
@Service
public class ClusterService extends BaseService {

  private static final Logger LOG = LoggerFactory.getLogger(ClusterService.class);
  private static WebClient webClient;
  
  @Autowired ClusterConfig clusterConfig; 

  public ClusterMachine getSingleLocalMachineFromCluster(ClusterGetLocalMachineRequest request) {
    LOG.info("Start - getLocalMachineFromCluster.");
    ObjectMapper mapper = new ObjectMapper();
    String responseJson = "";
    ObjectMapper objectMapper = new ObjectMapper();
    List<ClusterMachine> clusterMachines = new ArrayList<ClusterMachine>();

    try {
      String jsonBodyRequest = mapper.writeValueAsString(request);
      LOG.info("getLocalMachineFromCluster: " + jsonBodyRequest);
      ResponseEntity<String> response = webClient.post().uri(clusterConfig.getClusterUri()+"/transact/get/LocalMachineInfo")
          .body(Mono.just(jsonBodyRequest), String.class).retrieve()
          // Don't treat 4XX responses as errors:
          .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
          .toEntity(String.class)
          .timeout(Duration.ofSeconds(serviceTimeout))
          .block();
      responseJson = response.getBody();
      JsonNode jsonNode = mapper.readTree(responseJson);
      if(jsonNode.isArray()) 
      {
    	  //Got Results!
    	  clusterMachines = objectMapper.readValue(responseJson, new TypeReference<List<ClusterMachine>>() {});
          if(CollectionUtils.isEmpty(clusterMachines)) {
        	  return new ClusterMachine();
          }
          else 
          {
        	  return clusterMachines.get(0);
          }
      }else 
      {
    	  //Got Error/Nothing
    	  return new ClusterMachine();
      }
    } catch (IOException e) {
      LOG.error("Service Error throw exception: " +e);
      e.printStackTrace();
      throw new InternalServiceException("Invoking Cluster Service - Get Local Machine, got this error: " + e.getMessage());
    }
  }

  @PostConstruct
  private void getWebClientForCluster() throws SSLException {
    LOG.info("Creating WebClient for Cluster");
    SslContext context = SslContextBuilder.forClient()
        .trustManager(InsecureTrustManagerFactory.INSTANCE).build();

    ConnectionProvider provider = ConnectionProvider.builder("timeout")
        .maxIdleTime(Duration.ofSeconds(120)).evictInBackground(Duration.ofSeconds(300)).build();

    HttpClient httpClient = HttpClient.create(provider).secure(t -> t.sslContext(context));

    webClient = WebClient.builder().baseUrl(clusterConfig.getClusterBaseUri())
        .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
        .defaultHeader("appKey", clusterConfig.getClusterAppKey())
        .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
        .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
        .clientConnector(new ReactorClientHttpConnector(httpClient))
        .filters(exchangeFilterFunctions -> {
          exchangeFilterFunctions.add(logRequest());
          exchangeFilterFunctions.add(logResponse());
        }).build();
  }

}
