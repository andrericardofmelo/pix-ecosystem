package br.com.pix.common.error;

import lombok.Getter;

@Getter
public class PixException extends RuntimeException {

    private final PixErrorCode code;

    public PixException(PixErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public PixErrorCode getCode() {
        return code;
    }
}