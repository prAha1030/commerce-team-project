package com.commerceteam.admin.exception;

import com.commerceteam.common.ServiceException;
import org.springframework.http.HttpStatus;

public class AdminStatusNotActivateException extends ServiceException {
    public AdminStatusNotActivateException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}