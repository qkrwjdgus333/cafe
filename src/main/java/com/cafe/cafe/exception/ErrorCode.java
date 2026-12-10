package com.cafe.cafe.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "요청 값이 올바르지 않습니다"),
    INVALID_DATE(HttpStatus.BAD_REQUEST, "날짜 형식이 올바르지 않습니다 (yyyy-MM-dd)"),
    FUTURE_DATE_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "미래 날짜로는 정산할 수 없습니다"),
    EMPTY_SETTLEMENT(HttpStatus.BAD_REQUEST, "판매량이 모두 0입니다"),
    DUPLICATE_MENU_IN_SETTLEMENT(HttpStatus.BAD_REQUEST, "같은 메뉴가 두 번 들어왔습니다"),
    MENU_NOT_FOUND(HttpStatus.NOT_FOUND, "메뉴를 찾을 수 없습니다"),
    ALREADY_SETTLED(HttpStatus.CONFLICT, "이미 정산된 날짜입니다"),
    RECIPE_NOT_SET(HttpStatus.CONFLICT, "레시피가 등록되지 않은 메뉴입니다"),
    PACKAGING_NOT_SET(HttpStatus.CONFLICT, "포장재 데이터가 없습니다"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다");


    private final HttpStatus status;
    private final String defaultMessage;
    
}
