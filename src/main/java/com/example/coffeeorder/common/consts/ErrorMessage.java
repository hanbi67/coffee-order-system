package com.example.coffeeorder.common.consts;

public final class ErrorMessage {

    private ErrorMessage() {}

    // User
    public static final String MSG_USER_NOT_FOUND = "존재하지 않는 사용자입니다";
    public static final String MSG_USER_DUPLICATE_KEY = "이미 존재하는 사용자 식별값입니다";

    // Menu
    public static final String MSG_MENU_NOT_FOUND = "존재하지 않는 메뉴입니다";
    public static final String MSG_MENU_DUPLICATE_NAME = "이미 존재하는 메뉴 이름입니다";
    public static final String MSG_MENU_NOT_AVAILABLE = "현재 주문할 수 없는 메뉴입니다";

    // Point
    public static final String MSG_POINT_ACCOUNT_NOT_FOUND = "포인트 계좌를 찾을 수 없습니다";
    public static final String MSG_POINT_INVALID_CHARGE_AMOUNT = "충전 금액은 0보다 커야 합니다";
    public static final String MSG_POINT_INSUFFICIENT = "잔액이 부족합니다. 현재 잔액: %d, 필요 금액: %d";

    // Order
    public static final String MSG_ORDER_NOT_FOUND = "존재하지 않는 주문입니다";

    // Lock
    public static final String MSG_LOCK_INTERRUPTED = "락을 얻는 도중 작업이 중단되었습니다";
    public static final String MSG_LOCK_ACQUIRE_FAILED = "현재 요청이 많아 잠시 후 다시 시도해주세요";

    // Common
    public static final String MSG_INVALID_INPUT_VALUE = "잘못된 입력값입니다";
    public static final String MSG_INTERNAL_SERVER_ERROR = "서버 내부 오류가 발생했습니다";
}
