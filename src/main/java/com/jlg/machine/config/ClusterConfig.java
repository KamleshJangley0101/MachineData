package com.jlg.machine.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import lombok.Getter;
@Getter
@Component
public class ClusterConfig {
	
	// Cluster Config
	@Value("${cluster-config.base.uri}")
    private String clusterBaseUri;
    @Value("${cluster-config.uri}")
    private String clusterUri;
    @Value("${cluster-config.appKey}")
    private String clusterAppKey;
    @Value("${cluster-config.heartbeat.uri}")
    private String clusterHeartbeatUri;
}
