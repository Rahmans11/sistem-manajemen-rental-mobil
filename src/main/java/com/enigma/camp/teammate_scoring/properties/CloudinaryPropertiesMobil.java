package com.enigma.camp.teammate_scoring.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "cloudinary") //ambil dari app.properties
public class CloudinaryPropertiesMobil {

    private String cloudName;

    private String apiKey;

    private String apiSecret;
}
