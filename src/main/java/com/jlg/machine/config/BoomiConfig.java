package com.jlg.machine.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class BoomiConfig {
	
	@Value("${boomi-config.authKey}")
	private String authKey;	
	@Value("${boomi-config.serviceBaseUri}")
	private String serviceBaseUri;
  @Value("${boomi-config.heartbeatBaseUri}")
  private String heartbeatBaseUri;
  @Value("${boomi-config.heartbeatUri}")
  private String heartbeatUri;
	@Value("${boomi-config.authKeyGeneric}")
	private String authKeyGeneric;	

	public String getServiceBaseUri() {
		return serviceBaseUri;
	}

	public String getAuthKey() {
		return authKey;
	}

  public String getHeartbeatBaseUri() {
    return heartbeatBaseUri;
  }

  public String getHeartbeatUri() {
    return heartbeatUri;
  }

	public String getAuthKeyGeneric() {
		return authKeyGeneric;
	}

}
