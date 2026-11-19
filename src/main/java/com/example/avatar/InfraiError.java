package com.example.avatar;

public final class InfraiError extends Exception {
    private final int status;
    private final String code;

    public InfraiError(String code, int status) {
        super(code);
        this.code = code;
        this.status = status;
    }

    public String code() { return code; }
    public int status() { return status; }
}
