package com.enigma.camp.teammate_scoring.config;

import com.cloudinary.Cloudinary;
import com.enigma.camp.teammate_scoring.properties.CloudinaryPropertiesMobil;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableConfigurationProperties(CloudinaryPropertiesMobil.class)
public class CloudinaryConfigMobil {
    @Bean
    public Cloudinary cloudinary(CloudinaryPropertiesMobil propertiesMobil) {
        Map<String, String> konfigurasi = new HashMap<>();
        konfigurasi.put("cloud_name", propertiesMobil.getCloudName());
        konfigurasi.put("api_key", propertiesMobil.getApiKey());
        konfigurasi.put("api_secret", propertiesMobil.getApiSecret());
        konfigurasi.put("secure", "true");
        return new Cloudinary(konfigurasi);
    }
}
