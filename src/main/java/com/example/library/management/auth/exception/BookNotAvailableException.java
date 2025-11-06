package com.example.library.management.auth.exception;

public class BookNotAvailableException  extends BorrowException{
    public BookNotAvailableException(String message){
        super(message);
    }
}
