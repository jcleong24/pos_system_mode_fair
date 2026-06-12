package com.example.pos.shared;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}
