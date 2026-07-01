package com.sfj.digitalportal.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtProperties jwtProperties;
    private final PrivateKey privateKey;
    private final PublicKey publicKey;

    @Autowired
    public JwtService(JwtProperties jwtProperties, JwtKeyProvider jwtKeyProvider) {
        this.jwtProperties = jwtProperties;
        this.privateKey = jwtKeyProvider.loadPrivateKey(buildKeyPath(jwtProperties.getKeyLocation(), "private.key"));
        this.publicKey = jwtKeyProvider.loadPublicKey(buildKeyPath(jwtProperties.getKeyLocation(), "public.key"));
    }

    public long getAccessTokenValidity() {
        return jwtProperties.getAccessTokenValidity();
    }

    public long getRefreshTokenValidity() {
        return jwtProperties.getRefreshTokenValidity();
    }

    public String generateAccessToken(String username) {
        return generateToken(username, jwtProperties.getAccessTokenValidity());
    }

    public String generateRefreshToken(String username) {
        return generateToken(username, jwtProperties.getRefreshTokenValidity());
    }

    private String generateToken(String username, long validitySeconds) {
        try {
            Instant now = Instant.now();
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .issuer(jwtProperties.getIssuer())
                    .subject(username)
                    .issueTime(Date.from(now))
                    .expirationTime(Date.from(now.plusSeconds(validitySeconds)))
                    .jwtID(UUID.randomUUID().toString())
                    .build();

            JWSAlgorithm jwsAlgorithm = JWSAlgorithm.parse(jwtProperties.getAlgorithm());
            RSAKey rsaKey = new RSAKey.Builder((java.security.interfaces.RSAPublicKey) publicKey)
                    .privateKey((java.security.interfaces.RSAPrivateKey) privateKey)
                    .keyID(UUID.randomUUID().toString())
                    .build();

            SignedJWT signedJWT = new SignedJWT(
                    new com.nimbusds.jose.JWSHeader.Builder(jwsAlgorithm)
                            .keyID(rsaKey.getKeyID())
                            .build(),
                    claims);

            JWSSigner signer = new RSASSASigner(privateKey);
            signedJWT.sign(signer);
            return signedJWT.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException("Unable to generate JWT token", e);
        }
    }

    public boolean validateToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            JWSVerifier verifier = new RSASSAVerifier((java.security.interfaces.RSAPublicKey) publicKey);
            return signedJWT.verify(verifier) && signedJWT.getJWTClaimsSet().getExpirationTime().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    private String buildKeyPath(String keyLocation, String keyFileName) {
        if (keyLocation.endsWith("/") || keyLocation.endsWith("\\")) {
            return keyLocation + keyFileName;
        }
        return keyLocation + java.io.File.separator + keyFileName;
    }

    public String extractUsername(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            return signedJWT.getJWTClaimsSet().getSubject();
        } catch (Exception e) {
            throw new IllegalStateException("Unable to parse JWT token", e);
        }
    }
}
