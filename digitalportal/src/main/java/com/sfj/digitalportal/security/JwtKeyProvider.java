package com.sfj.digitalportal.security;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Component
public class JwtKeyProvider {

    private static final String RSA = "RSA";

    public PrivateKey loadPrivateKey(String keyPath) {
        try {
            byte[] keyBytes = readKeyBytes(keyPath);
            String keyString = new String(keyBytes)
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] decoded = Base64.getDecoder().decode(keyString);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decoded);
            return KeyFactory.getInstance(RSA).generatePrivate(keySpec);
        } catch (IOException | NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Unable to load RSA private key", e);
        }
    }

    public PublicKey loadPublicKey(String keyPath) {
        try {
            byte[] keyBytes = readKeyBytes(keyPath);
            String keyString = new String(keyBytes)
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] decoded = Base64.getDecoder().decode(keyString);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decoded);
            return KeyFactory.getInstance(RSA).generatePublic(keySpec);
        } catch (IOException | NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Unable to load RSA public key", e);
        }
    }

    private byte[] readKeyBytes(String keyPath) throws IOException {
        if (keyPath.startsWith("classpath:")) {
            return Files.readAllBytes(new ClassPathResource(keyPath.substring(10)).getFile().toPath());
        }
        return Files.readAllBytes(Path.of(keyPath));
    }
}
