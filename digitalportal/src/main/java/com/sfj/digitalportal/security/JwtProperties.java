package com.sfj.digitalportal.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "jwt")
@Data
public class JwtProperties {
    private String issuer;
    private String algorithm;
    private long accessTokenValidity;
    private long refreshTokenValidity;
    private String keyLocation;
}
