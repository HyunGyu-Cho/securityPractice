package com.example.securityPractice.exception.Signup;

public class SignupException extends RuntimeException {

    private final SignupErrorCode errorCode;

    public SignupException(SignupErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public SignupException(SignupErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
    }

    public SignupErrorCode getErrorCode() {
        return errorCode;
    }
}