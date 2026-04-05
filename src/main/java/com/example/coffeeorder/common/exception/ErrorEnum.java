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
    ERR_USER_NOT_FOUND(HttpStatus.NOT_FOUND, ErrorMessage.MSG_USER_NOT_FOUND),

    // Menu
    ERR_MENU_NOT_FOUND(HttpStatus.NOT_FOUND, ErrorMessage.MSG_MENU_NOT_FOUND),
    ERR_MENU_DUPLICATE_NAME(HttpStatus.CONFLICT, ErrorMessage.MSG_MENU_DUPLICATE_NAME),
    ERR_MENU_NOT_AVAILABLE(HttpStatus.BAD_REQUEST, ErrorMessage.MSG_MENU_NOT_AVAILABLE),

    // Point
    ERR_POINT_ACCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND, ErrorMessage.MSG_POINT_ACCOUNT_NOT_FOUND),
    ERR_POINT_INVALID_CHARGE_AMOUNT(HttpStatus.BAD_REQUEST, ErrorMessage.MSG_POINT_INVALID_CHARGE_AMOUNT),
    ERR_POINT_INSUFFICIENT(HttpStatus.BAD_REQUEST, ErrorMessage.MSG_POINT_INSUFFICIENT),

    // Order
    ERR_ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, ErrorMessage.MSG_ORDER_NOT_FOUND),

    // Lock
    ERR_LOCK_INTERRUPTED(HttpStatus.INTERNAL_SERVER_ERROR, ErrorMessage.MSG_LOCK_INTERRUPTED),
    ERR_LOCK_ACQUIRE_FAILED(HttpStatus.CONFLICT, ErrorMessage.MSG_LOCK_ACQUIRE_FAILED),

    // Common
    ERR_INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, ErrorMessage.MSG_INVALID_INPUT_VALUE),
    ERR_INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, ErrorMessage.MSG_INTERNAL_SERVER_ERROR);

    private final HttpStatus httpStatus;
    private final String errorMessage;
}
