package com.example.accountbook.common;

public class BizException extends RuntimeException {

    private final Integer code;

    public BizException(String message) {
        this(ErrorCode.BUSINESS_ERROR.getCode(), message);
    }

    public BizException(ErrorCode errorCode) {
        this(errorCode.getCode(), errorCode.getMessage());
    }

    public BizException(ErrorCode errorCode, String message) {
        this(errorCode.getCode(), message);
    }

    public BizException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
