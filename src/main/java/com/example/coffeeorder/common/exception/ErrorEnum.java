package com.example.coffeeorder.common.exception;

import com.example.coffeeorder.common.consts.ErrorMessage;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorEnum {

    // User
    ERR_USER_DUPLICATE_KEY(HttpStatus.CONFLICT, ErrorMessage.MSG_USER_DUPLICATE_KEY),

    // Menu
    ERR_MENU_NOT_FOUND(HttpStatus.NOT_FOUND, ErrorMessage.MSG_MENU_NOT_FOUND),
    ERR_MENU_DUPLICATE_NAME(HttpStatus.CONFLICT, ErrorMessage.MSG_MENU_DUPLICATE_NAME),

    // Common
    ERR_INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, ErrorMessage.MSG_INVALID_INPUT_VALUE),
    ERR_INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, ErrorMessage.MSG_INTERNAL_SERVER_ERROR);

    private final HttpStatus httpStatus;
    private final String errorMessage;
}
