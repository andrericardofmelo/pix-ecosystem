package br.com.pix.common.ids;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/** Gera EndToEndId no formato E<yyyyMMddHHmm><11 alfanum>. */
public final class EndToEndIdGenerator {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmm").withZone(ZoneOffset.UTC);
    private static final String ALPHANUM = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RND = new SecureRandom();

    private EndToEndIdGenerator() {
    }

    public static String generate(String ispb) {
        StringBuilder sb = new StringBuilder(32);
        sb.append('E');
        sb.append(FMT.format(Instant.now()));
        String paddedIspb = ispb.length() >= 8 ? ispb.substring(0, 8) : String.format("%8s", ispb).replace(' ', '0');
        sb.append(paddedIspb, 0, Math.min(8, paddedIspb.length()));
        while (sb.length() < 32) {
            sb.append(ALPHANUM.charAt(RND.nextInt(ALPHANUM.length())));
        }
        return sb.substring(0, 32);
    }
}