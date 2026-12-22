package com.sentinelsla.incident.controller;

import java.util.NoSuchElementException;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail handleNotFound(NoSuchElementException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        detail.setTitle("Ressource introuvable");
        return detail;
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ProblemDetail handleFeignNotFound(FeignException.NotFound ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                "Service surveillé introuvable dans monitor-service.");
        detail.setTitle("Cible introuvable");
        return detail;
    }

    @ExceptionHandler(FeignException.class)
    public ProblemDetail handleFeignError(FeignException ex) {
        HttpStatus status = ex.status() == 401 ? HttpStatus.UNAUTHORIZED : HttpStatus.BAD_GATEWAY;
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(status,
                "Erreur lors de l'appel synchrone vers monitor-service : HTTP " + ex.status());
        detail.setTitle("Erreur inter-microservices");
        return detail;
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ProblemDetail handleBadRequest(RuntimeException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        detail.setTitle("Requête invalide");
        return detail;
    }
}
