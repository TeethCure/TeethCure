package com.example.backend.global.exception.errorcode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum CharacterExceptionCode implements ExceptionCode {
    CHARACTER_NOT_FOUND(HttpStatus.NOT_FOUND, "C001", "존재하지 않는 캐릭터입니다."),
    ;

    private final HttpStatus httpStatus;
    private final String exceptionCode;
    private final String exceptionMessage;

}
