package com.cosmicdeflation.cryptogenerator.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "external.import-request")
@Data
public class ImportRequestPropertiesConfiguration {

    private String schema;
    private String host;
    private Integer port;
    private int timeout;

    private String username;
    private String password;

}
