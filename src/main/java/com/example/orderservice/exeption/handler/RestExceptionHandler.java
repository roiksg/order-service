package com.example.orderservice.exeption.handler;

import com.example.orderservice.exeption.AccessForbiddenException;
import com.example.orderservice.exeption.BadRequestException;
import com.example.orderservice.exeption.ConflictException;
import com.example.orderservice.exeption.ExternalServiceException;
import com.example.orderservice.exeption.InternalServerException;
import com.example.orderservice.exeption.InvalidTokenException;
import com.example.orderservice.exeption.JsonProcessingException;
import com.example.orderservice.exeption.NotFoundException;
import com.example.orderservice.exeption.PreconditionFailedException;
import com.example.orderservice.exeption.SerializationException;
import com.example.orderservice.exeption.TooManyRequestsException;
import com.example.orderservice.exeption.UnauthorizedException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RestExceptionHandler {

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NotFoundException.class)
    public ErrorResponseDto handleNotFoundException(RuntimeException e) {
        return new ErrorResponseDto(e.getMessage());
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(BadRequestException.class)
    public ErrorResponseDto handleBadRequestException(RuntimeException e) {
        return new ErrorResponseDto(e.getMessage());
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(InternalServerException.class)
    public ErrorResponseDto handleInternalServerException(RuntimeException e) {
        return new ErrorResponseDto(e.getMessage());
    }

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(UnauthorizedException.class)
    public ErrorResponseDto handleUnauthorized(RuntimeException e) {
        return new ErrorResponseDto(e.getMessage());
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(InvalidTokenException.class)
    public ErrorResponseDto handleInvalidTokenException(RuntimeException e) {
        return new ErrorResponseDto(e.getMessage());
    }

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(AccessForbiddenException.class)
    public ErrorResponseDto handleForbiddenException(RuntimeException e) {
        return new ErrorResponseDto(e.getMessage());
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(JsonProcessingException.class)
    public ErrorResponseDto handleJsonProcessingException(RuntimeException e) {
        return new ErrorResponseDto(e.getMessage());
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(SerializationException.class)
    public ErrorResponseDto handleSerializationException(RuntimeException e) {
        return new ErrorResponseDto(e.getMessage());
    }

    @ResponseStatus(HttpStatus.PRECONDITION_FAILED)
    @ExceptionHandler(PreconditionFailedException.class)
    public ErrorResponseDto handlePreconditionFailedException(RuntimeException e) {
        return new ErrorResponseDto(e.getMessage());
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(ConflictException.class)
    public ErrorResponseDto handleConflictException(RuntimeException e) {
        return new ErrorResponseDto(e.getMessage());
    }
    @ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
    @ExceptionHandler(TooManyRequestsException.class)
    public ErrorResponseDto handleTooManyRequests(TooManyRequestsException e) {
        return new ErrorResponseDto(e.getMessage());
    }

    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    @ExceptionHandler(ExternalServiceException.class)
    public ErrorResponseDto handleExternalServiceException(ExternalServiceException e) {
        return new ErrorResponseDto("External service failure: " + e.getMessage());
    }
}