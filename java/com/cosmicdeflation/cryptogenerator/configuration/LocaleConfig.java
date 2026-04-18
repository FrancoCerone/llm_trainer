package com.cosmicdeflation.cryptogenerator.configuration;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

import java.util.Locale;

@Configuration
public class LocaleConfig {

    @PostConstruct
    public void init() {
        // Imposta il locale predefinito a US
        Locale.setDefault(Locale.US);
    }
}
