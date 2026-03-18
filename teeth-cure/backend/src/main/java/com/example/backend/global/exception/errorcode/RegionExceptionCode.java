package com.example.backend.global.exception.errorcode;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum RegionExceptionCode implements ExceptionCode {

    REGION_NOT_FOUND(HttpStatus.NOT_FOUND, "R001", "해당 구역이 존재하지 않습니다."),
    ;

    private final HttpStatus httpStatus;
    private final String exceptionCode;
    private final String exceptionMessage;
}
