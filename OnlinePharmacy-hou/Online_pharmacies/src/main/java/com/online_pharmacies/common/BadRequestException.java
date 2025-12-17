package com.online_pharmacies.common;

/**
 * @author Wang
 */
public class BadRequestException extends RuntimeException{
    public BadRequestException(String message) {
        super(message);
    }
}
