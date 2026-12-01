package br.com.pix.common.ids;

import java.util.regex.Pattern;

public final class PixKeyValidator {

    private static final Pattern CPF = Pattern.compile("^\\d{11}$");
    private static final Pattern CNPJ = Pattern.compile("^\\d{14}$");
    private static final Pattern PHONE = Pattern.compile("^\\+55\\d{10,11}$");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern EVP = Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");

    private PixKeyValidator() {
    }

    public enum KeyType {
        CPF, CNPJ, PHONE, EMAIL, EVP
    }

    public static KeyType detect(String key) {
        if (CPF.matcher(key).matches()) {
            return KeyType.CPF;
        }
        if (CNPJ.matcher(key).matches()) {
            return KeyType.CNPJ;
        }
        if (PHONE.matcher(key).matches()) {
            return KeyType.PHONE;
        }
        if (EMAIL.matcher(key).matches()) {
            return KeyType.EMAIL;
        }
        if (EVP.matcher(key).matches()) {
            return KeyType.EVP;
        }
        throw new IllegalArgumentException("Chave Pix invalida: " + key);
    }
}