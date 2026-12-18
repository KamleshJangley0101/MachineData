package com.jlg.machine.services;

import com.jlg.machine.dto.HealthCheckResponseVO;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import jakarta.annotation.PostConstruct;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;
import javax.net.ssl.SSLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class HealthCheckService extends BaseService {
  private static WebClient webClient;

  /**
   * Get health status for downstream services (ATG, ClearSky QAPI)
   *
   * @return List of HealthCheckResponseVO with health status for each service
   */
  public List<HealthCheckResponseVO> checkAllHealthEndpoints() {
    List<HealthCheckResponseVO> responseList = new ArrayList<>();
    responseList.add(checkAtgHealth());
    responseList.add(checkClearSkyHealth());
    responseList.add(checkBoomiHealth());
    return responseList;
  }

  /**
   * Check health of Boomi service
   *
   * @return HealthCheckResponseVO with health status of Boomi service
   */
  private HealthCheckResponseVO checkBoomiHealth() {
    HealthCheckResponseVO healthCheckResponse = new HealthCheckResponseVO();
    healthCheckResponse.setService("Boomi");
    String heartbeatUri = getBoomiHeartbeatUri();

    try {
      ResponseEntity<Void> response = webClient.get()
          .uri(heartbeatUri)
          .retrieve()
          .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
          .toBodilessEntity()
          .timeout(Duration.ofSeconds(serviceTimeout))
          .block();

      healthCheckResponse.setAvailable(response.getStatusCode() == HttpStatus.OK ? "true" : "false");
    } catch (Exception e) {
      healthCheckResponse.setAvailable("false");
    }
    return healthCheckResponse;
  }

  /**
   * Check health of ATG service
   *
   * @return HealthCheckResponseVO with health status of ATG service
   */
  private HealthCheckResponseVO checkAtgHealth() {
    HealthCheckResponseVO healthCheckResponse = new HealthCheckResponseVO();
    healthCheckResponse.setService("ATG");
    String heartbeatUri = getAtgHeartbeatUri();

    try {
      ResponseEntity<Void> response = webClient.get()
          .uri(heartbeatUri)
          .retrieve()
          .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
          .toBodilessEntity()
          .timeout(Duration.ofSeconds(serviceTimeout))
          .block();

      healthCheckResponse.setAvailable(response.getStatusCode() == HttpStatus.OK ? "true" : "false");
    } catch (Exception e) {
      healthCheckResponse.setAvailable("false");
    }
    return healthCheckResponse;
  }

  /**
   * Calls the ClearSky QAPI heartbeat endpoint to verify its availability.
   *
   * @return HealthCheckResponseVO with the service set to "ClearSky QAPI" and the availability flag
   *         set to "true" if the service is up, otherwise "false".
   */

  public HealthCheckResponseVO checkClearSkyHealth() {
    HealthCheckResponseVO healthCheckResponse = new HealthCheckResponseVO();
    healthCheckResponse.setService("ClearSky");
    String heartbeatUri = getClearSkyHeartbeatUri();

    try {
      String responseJson = webClient.get()
          .uri(heartbeatUri)
          .retrieve()
          .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
          .bodyToMono(String.class)
          .timeout(Duration.ofSeconds(serviceTimeout))
          .block();

      healthCheckResponse.setAvailable(StringUtils.isNotBlank(responseJson) ? "true" : "false");
    } catch (Exception e) {
      healthCheckResponse.setAvailable("false");
    }
    return healthCheckResponse;
  }
  private String getAtgHeartbeatUri() {
    return atgConfig.getServiceBaseUri() + atgConfig.getAtgHeartbeatUri();
  }
  private String getClearSkyHeartbeatUri() {
    return aksConfig.getServiceBaseUri() + aksConfig.getQapiUri() + aksConfig.getHeartbeatUri();
  }

  private String getBoomiHeartbeatUri() {
    return boomiConfig.getHeartbeatBaseUri() + boomiConfig.getHeartbeatUri();
  }

  @PostConstruct
  private void getWebClient() throws SSLException {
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
}
