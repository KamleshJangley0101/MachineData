package com.jlg.machine.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "atg-config")
public class AtgConfig {

	private String serviceBaseUri;
	private String appKey;
	private String atgHeartbeatUri;
	
	
	public String getAtgHeartbeatUri() {
		return atgHeartbeatUri;
	}	
	public void setAtgHeartbeatUri(String atgHeartbeatUri) {
		this.atgHeartbeatUri = atgHeartbeatUri;
	}

	public String getServiceBaseUri() {
		return serviceBaseUri;
	}

	public void setServiceBaseUri(String serviceBaseUri) {
		this.serviceBaseUri = serviceBaseUri;
	}

	public String getAppKey() {
		return appKey;
	}

	public void setAppKey(String appKey) {
		this.appKey = appKey;
	}

	public AtgConfig(String serviceBaseUri) {
		super();
		this.serviceBaseUri = serviceBaseUri;
	}

	public AtgConfig() {
		super();
	}

}
