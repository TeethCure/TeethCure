package com.example.backend.global.exception.errorcode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ProfileExceptionCode implements ExceptionCode {

    PROFILE_NOT_FOUND(HttpStatus.NOT_FOUND, "P001", "프로필이 존재하지 않습니다."),
    PROFILE_LIMIT_EXCEEDED(HttpStatus.BAD_REQUEST, "P002", "계정 당 생성 가능한 프로필 수를 초과했습니다."),
    PROFILE_CHARACTER_NOT_FOUND(HttpStatus.NOT_FOUND, "P003", "프로필 캐릭터가 존재하지 않습니다."),
    ;

    private final HttpStatus httpStatus;
    private final String exceptionCode;
    private final String exceptionMessage;
}

