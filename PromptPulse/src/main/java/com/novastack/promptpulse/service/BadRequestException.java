package com.novastack.promptpulse.service;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}