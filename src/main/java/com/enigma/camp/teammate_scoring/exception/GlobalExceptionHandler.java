package com.enigma.camp.teammate_scoring.exception;

import com.enigma.camp.teammate_scoring.dto.response.WebResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.channels.AcceptPendingException;
import java.util.Map;
import java.util.stream.Collectors;

@ControllerAdvice
@RestController
@RequiredArgsConstructor
public class GlobalExceptionHandler {
    private final MessageSource messageSource;

//    // Handle BusinessException (custom error)
//    @ExceptionHandler(BusinessException.class)
//    public ResponseEntity<WebResponse<String>> handleBusinessException(BusinessException ex) {
//        return ResponseEntity
//                .status(HttpStatus.BAD_REQUEST)
//                .body(WebResponse.error(ex.getErrorCode(), ex.getMessage()));
//    }
//
//    // Handle validasi input (MethodArgumentNotValidException)
//    @ExceptionHandler(MethodArgumentNotValidException.class)
//    public ResponseEntity<WebResponse<Map<String, String>>> handleValidationExceptions(
//            MethodArgumentNotValidException ex) {
//        Map<String, String> errors = ex.getBindingResult()
//                .getFieldErrors()
//                .stream()
//                .collect(Collectors.toMap(
//                        FieldError::getField,
//                        fieldError -> fieldError.getDefaultMessage() != null
//                                ? fieldError.getDefaultMessage()
//                                : "Invalid value"
//                ));
//        return ResponseEntity
//                .badRequest()
//                .body(WebResponse.error("VALIDATION_ERROR", "Validation failed", errors));
//    }
//
//    // Handle error 404 (Data tidak ditemukan)
//    @ExceptionHandler(EntityNotFoundException.class)
//    public ResponseEntity<WebResponse<String>> handleEntityNotFound(EntityNotFoundException ex) {
//        return ResponseEntity
//                .status(HttpStatus.NOT_FOUND)
//                .body(WebResponse.error("NOT_FOUND", ex.getMessage()));
//    }
//
//    // Handle error 403 (Akses ditolak)
//    @ExceptionHandler(AccessDeniedException.class)
//    public ResponseEntity<WebResponse<String>> handleAccessDenied(AccessDeniedException ex) {
//        return ResponseEntity
//                .status(HttpStatus.FORBIDDEN)
//                .body(WebResponse.error("FORBIDDEN", "Access denied"));
//    }
//
//    // Handle error umum (500)
//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<WebResponse<String>> handleAllException(Exception ex) {
//        return ResponseEntity
//                .status(HttpStatus.INTERNAL_SERVER_ERROR)
//                .body(WebResponse.error("INTERNAL_ERROR", "Terjadi kesalahan sistem"));
//    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<WebResponse<String>> handleResponseStatusException(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode())
                .body(WebResponse.error(
                        ex.getStatusCode().toString(),
                        ex.getReason()
                ));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<WebResponse<String>> handleBusinessException(BusinessException ex){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(WebResponse.error(ex.getErrorCode(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<WebResponse<Map<String, String>>> handleValidationExceptions(
            MethodArgumentNotValidException ex){
        Map<String, String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> fieldError.getDefaultMessage()
                                != null ? fieldError.getDefaultMessage()
                                : "Invalid Value"
                ));
        return ResponseEntity.badRequest()
                .body(WebResponse.error("Validation Errors!", "Invalid Input!", errors));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<WebResponse<String>> handleEntityNotFound(EntityNotFoundException ex){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(WebResponse.error("NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(AcceptPendingException.class)
    public ResponseEntity<WebResponse<String>> handleAccessDenied(AccessDeniedException ex){
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(WebResponse.error("FORBIDDEN", "Access ditolak!"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<WebResponse<String>> handleAllException(Exception ex){
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(WebResponse.error("INTERNAL_ERROR", "Terjadi kesalahan pada sistem"));
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<WebResponse<String>> handleAuthorizationDenied(AuthorizationDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(WebResponse.error("FORBIDDEN", "Access denied"));
    }
}
// note: program ini diupdate saat menambahkan fitur get user by id