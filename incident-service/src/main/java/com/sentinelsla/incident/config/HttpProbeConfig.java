package com.sentinelsla.incident.config;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * RestClient Spring Boot 4 configuré avec timeout pour sonder les APIs cibles
 * (remplace RestTemplate, déprécié dans Spring Boot 4.2).
 */
@Configuration
public class HttpProbeConfig {

    @Bean
    public RestClient probeRestClient(@Value("${sentinel.probe.timeout-ms:4000}") long timeoutMs) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(timeoutMs))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofMillis(timeoutMs));
        return RestClient.builder()
                .requestFactory(factory)
                .build();
    }
}
