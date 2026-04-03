package com.example.coffeeorder.common.exception;

import lombok.Getter;

@Getter
public class ServiceException extends RuntimeException{

    private final ErrorEnum errorEnum;

    public ServiceException(ErrorEnum errorEnum) {
        super(errorEnum.getErrorMessage());
        this.errorEnum = errorEnum;
    }

    // %s, %d 등 포맷 인자가 필요한 메시지에 사용
    public ServiceException(ErrorEnum errorEnum, Object... args) {
        super(String.format(errorEnum.getErrorMessage(), args));
        this.errorEnum = errorEnum;
    }
}
