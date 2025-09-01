package com.happytesting.core.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.experimental.UtilityClass;

@UtilityClass
public class JwtUtils {

    public static PrivateKey loadPrivateKey(Path privateKeyPath) throws IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        return generatePrivateKey(new String(Files.readAllBytes(privateKeyPath)));
    }

    public static PrivateKey generatePrivateKey(String keyValue) throws NoSuchAlgorithmException, InvalidKeySpecException {
        String key = keyValue
                .replaceAll("-----\\w+ PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] decoded = java.util.Base64.getDecoder().decode(key);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(decoded);
        return KeyFactory.getInstance("RSA").generatePrivate(spec);
    }

    public static String createSignedJwt(String clientId, String user, String audience, PrivateKey privateKey) throws JOSEException {
        JWSSigner signer = new RSASSASigner(privateKey);

        JWSHeader jwsHeader = new JWSHeader.Builder(JWSAlgorithm.RS256)
                .type(JOSEObjectType.JWT)
                .build();

        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .issuer(clientId)
                .subject(user)
                .audience(audience)
                .expirationTime(Date.from(Instant.now().plus(1, ChronoUnit.MINUTES)))
                .build();

        SignedJWT signedJWT = new SignedJWT(jwsHeader, claimsSet);
        signedJWT.sign(signer);

        return signedJWT.serialize();
    }
}
