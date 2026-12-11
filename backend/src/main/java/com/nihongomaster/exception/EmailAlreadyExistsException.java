package com.nihongomaster.exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException() {
        super("Email này đã được đăng ký");
    }
}
