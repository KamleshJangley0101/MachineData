package com.jlg.machine.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Setter
@Getter
@Configuration
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "aks-config")
public class AKSConfig {

    private String serviceBaseUri;
    private String twxUri;
    private String twxAppKey;
    private String qapiUri;
    private String qapiAppKey;
    private String certmgrUri;
    private String certmgrAppKey;
    private String csrProcessorAppKey;
    private String clusterUri;
    private String clusterAppKey;
    private String orbitalUri;
    private String orbitalAppKey;
    private String commanderUri;
    private String commanderAppKey;
    private String connectionEstUri;
    private String dacRequestUri;
    private String machineConfigUri;
    private String chargerIndRequestUri;
    private String heartbeatUri;


    public AKSConfig(String serviceBaseUri) {
        super();
        this.serviceBaseUri = serviceBaseUri;
    }

    public AKSConfig() {
        super();
    }

}
