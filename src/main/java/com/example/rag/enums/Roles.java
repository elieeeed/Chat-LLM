package com.example.rag.enums;

public enum Roles {
    USER("USER"), ADMIN("ADMIN"), BOT("BOT"),
    ;
    private String code;

    Roles(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }
}
