package com.happytesting.aws.snowflake.config;

import java.io.IOException;
import java.io.StringReader;
import java.security.PrivateKey;
import java.security.Security;

import net.snowflake.client.jdbc.SnowflakeConnection;
import org.bouncycastle.asn1.pkcs.PrivateKeyInfo;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.bouncycastle.openssl.jcajce.JceOpenSSLPKCS8DecryptorProviderBuilder;
import org.bouncycastle.operator.InputDecryptorProvider;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.pkcs.PKCS8EncryptedPrivateKeyInfo;
import org.bouncycastle.pkcs.PKCSException;

public class PrivateKeyReader {

    private final String key;
    private final String passphrase;

    public PrivateKeyReader(SnowflakeConnection connection) {
        this.key = connection.getKey();
        this.passphrase = connection.getPassphrase();
        Security.addProvider(new BouncyCastleProvider());
    }

    // Based on example from https://docs.snowflake.com/en/developer-guide/jdbc/jdbc-configure#label-jdbc-private-key-auth-example
    public PrivateKey getPrivetKey() throws IOException, OperatorCreationException, PKCSException {
        PEMParser parser = new PEMParser(new StringReader(getPrivateKeyP8FileFormat()));
        var pemObject = parser.readObject();

        PrivateKeyInfo privateKeyInfo = null;
        if (pemObject instanceof PrivateKeyInfo privetKey) {
            privateKeyInfo = privetKey;
        } else if (pemObject instanceof PKCS8EncryptedPrivateKeyInfo encryptedPrivetKey) {
            InputDecryptorProvider pkcs8Prov = new JceOpenSSLPKCS8DecryptorProviderBuilder().build(passphrase.toCharArray());
            privateKeyInfo = encryptedPrivetKey.decryptPrivateKeyInfo(pkcs8Prov);
        }
        parser.close();

        var converter = new JcaPEMKeyConverter().setProvider(BouncyCastleProvider.PROVIDER_NAME);
        return converter.getPrivateKey(privateKeyInfo);
    }

    private String getPrivateKeyP8FileFormat() {
        StringBuilder stringBuilder = new StringBuilder(this.key);
        for (int i = 0; i < this.key.length(); i += 64) {
            stringBuilder.insert(i, "\n");
        }
        stringBuilder.insert(0, "-----BEGIN ENCRYPTED PRIVATE KEY-----")
                .append("\n-----END ENCRYPTED PRIVATE KEY-----\n");
        return stringBuilder.toString();
    }
}
