package com.test.secondbuy.controller;


import com.test.secondbuy.dto.DefaultErrorResponseV1;
import com.test.secondbuy.exception.BadRequestException;
import com.test.secondbuy.exception.DataConflictException;
import com.test.secondbuy.exception.NotFoundException;
import com.test.secondbuy.exception.UnauthorizedAccessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Clock;
import java.time.OffsetDateTime;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class ExceptionHandlingController {


    private final Clock clock;

    @ExceptionHandler(NotFoundException.class)
    private ResponseEntity<DefaultErrorResponseV1> notFoundException(
            NotFoundException ex
    ) {
        log.error(ex.getMessage(), ex);
        final var response = new DefaultErrorResponseV1();
        response.setMessage(ex.getMessage());
        response.setStatusCode(404);
        response.setTimestamp(OffsetDateTime.now(clock));
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }

    @ExceptionHandler(UnauthorizedAccessException.class)
    private ResponseEntity<DefaultErrorResponseV1> unauthorizedException(
            UnauthorizedAccessException ex
    ) {
        log.error(ex.getMessage(), ex);
        final var response = new DefaultErrorResponseV1();
        response.setMessage(ex.getMessage());
        response.setStatusCode(401);
        response.setTimestamp(OffsetDateTime.now(clock));
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(response);
    }

    @ExceptionHandler(DataConflictException.class)
    private ResponseEntity<DefaultErrorResponseV1> unauthorizedException(
            DataConflictException ex
    ) {
        log.error(ex.getMessage(), ex);
        final var response = new DefaultErrorResponseV1();
        response.setMessage(ex.getMessage());
        response.setStatusCode(409);
        response.setTimestamp(OffsetDateTime.now(clock));
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(response);
    }

    @ExceptionHandler(BadRequestException.class)
    private ResponseEntity<DefaultErrorResponseV1> unauthorizedException(
            BadRequestException ex
    ) {
        log.error(ex.getMessage(), ex);
        final var response = new DefaultErrorResponseV1();
        response.setMessage(ex.getMessage());
        response.setStatusCode(400);
        response.setTimestamp(OffsetDateTime.now(clock));
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }


    @ExceptionHandler(Exception.class)
    private ResponseEntity<DefaultErrorResponseV1> exception(
            Exception ex
    ) {
        log.error(ex.getMessage(), ex);
        final var response = new DefaultErrorResponseV1();
        response.setMessage(ex.getMessage());
        response.setStatusCode(500);
        response.setTimestamp(OffsetDateTime.now(clock));
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }

}
