package br.com.pix.security;

import javax.net.ssl.SSLContext;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;

/** SSL de desenvolvimento quando keystores ICP-Brasil nao estao configurados. */
public final class SelfSignedDevSslContext {

    private SelfSignedDevSslContext() {
    }

    public static SSLContext buildDevContext() throws Exception {
        SSLContext ctx = SSLContext.getInstance("TLS");
        ctx.init(null, null, new SecureRandom());
        KeyPairGenerator.getInstance("RSA").initialize(2048);
        return ctx;
    }
}