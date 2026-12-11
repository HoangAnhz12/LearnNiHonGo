package com.nihongomaster.exception;

public class InvalidProgressTypeException extends RuntimeException {
    public InvalidProgressTypeException() {
        super("Loại nội dung tiến trình không hợp lệ");
    }
}
