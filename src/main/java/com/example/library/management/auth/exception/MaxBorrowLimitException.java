package com.example.library.management.auth.exception;

public class MaxBorrowLimitException extends BorrowException{
    public MaxBorrowLimitException(String message){
        super(message);
    }
}
