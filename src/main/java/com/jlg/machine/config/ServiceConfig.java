package com.jlg.machine.config;


import javax.sql.DataSource;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "service-config")
public class ServiceConfig {
	
    private boolean emailEnabled;
    private String aksEnv;
    private String uamBaseUrl;
    private String uamAppKey;
    private String oleClientId;
    private boolean cleanUpJobEnabled;
    private boolean loadMachinesEnabled;
    
	public boolean isEmailEnabled() {
		return emailEnabled;
	}

	public void setEmailEnabled(boolean emailEnabled) {
		this.emailEnabled = emailEnabled;
	}

	public String getAksEnv() {
		return aksEnv;
	}

	public void setAksEnv(String aksEnv) {
		this.aksEnv = aksEnv;
	}
	
	 public String getUamBaseUrl() {
		return uamBaseUrl;
	}

	public void setUamBaseUrl(String uamBaseUrl) {
		this.uamBaseUrl = uamBaseUrl;
	}

	public String getUamAppKey() {
		return uamAppKey;
	}

	public void setUamAppKey(String uamAppKey) {
		this.uamAppKey = uamAppKey;
	}

	public String getOleClientId() {
		return oleClientId;
	}

	public void setOleClientId(String oleClientId) {
		this.oleClientId = oleClientId;
	}

	public boolean isCleanUpJobEnabled() {
		return cleanUpJobEnabled;
	}

	public void setCleanUpJobEnabled(boolean cleanUpJobEnabled) {
		this.cleanUpJobEnabled = cleanUpJobEnabled;
	}

	public boolean isLoadMachinesEnabled() {
		return loadMachinesEnabled;
	}

	public void setLoadMachinesEnabled(boolean loadMachinesEnabled) {
		this.loadMachinesEnabled = loadMachinesEnabled;
	}

	@Bean
	    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
	        return new JdbcTemplate(dataSource);
	    }
}
