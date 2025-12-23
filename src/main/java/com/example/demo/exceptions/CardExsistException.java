package com.example.demo.exceptions;

public class CardExsistException extends RuntimeException{
    public CardExsistException(String message) {
        super(message);
    }
}
