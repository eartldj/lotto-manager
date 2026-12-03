package com.starter.common.exception;

import com.starter.common.api.ApiResponse;
import java.util.stream.Collectors;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * 모든 예외를 ApiResponse 포맷으로 변환한다.
 * 서버 내부 예외의 상세 내용은 클라이언트에 노출하지 않고 로그에만 남긴다.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
  private static final String FIELD_MESSAGE_FORMAT = "%s: %s";
  private static final String MESSAGE_DELIMITER = ", ";

  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException e) {
    ErrorCode errorCode = e.getErrorCode();
    log.warn("업무 예외 발생: code={}, message={}", errorCode, e.getMessage());
    return ResponseEntity.status(errorCode.getStatus())
        .body(ApiResponse.fail(errorCode, e.getMessage()));
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(ConstraintViolationException e) {
    String message = e.getConstraintViolations().stream()
        .map(violation -> violation.getMessage())
        .collect(Collectors.joining(MESSAGE_DELIMITER));
    log.warn("제약 조건 위반: {}", message);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ApiResponse.fail(ErrorCode.INVALID_INPUT, message));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception e) {
    log.error("처리되지 않은 예외 발생", e);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(ApiResponse.fail(ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.getMessage()));
  }

  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
    String message = ex.getBindingResult().getFieldErrors().stream()
        .map(this::toFieldMessage)
        .collect(Collectors.joining(MESSAGE_DELIMITER));
    log.warn("요청 값 검증 실패: {}", message);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ApiResponse.fail(ErrorCode.INVALID_INPUT, message));
  }

  /**
   * Spring MVC 표준 예외(404, 405, 415 등)를 같은 응답 포맷으로 맞춘다.
   */
  @Override
  protected ResponseEntity<Object> handleExceptionInternal(
      Exception ex, Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
    ErrorCode errorCode = ErrorCode.fromStatus(statusCode);
    log.warn("MVC 예외 발생: status={}, type={}", statusCode.value(), ex.getClass().getSimpleName());
    return ResponseEntity.status(statusCode)
        .headers(headers)
        .body(ApiResponse.fail(errorCode, errorCode.getMessage()));
  }

  private String toFieldMessage(FieldError fieldError) {
    return String.format(FIELD_MESSAGE_FORMAT, fieldError.getField(), fieldError.getDefaultMessage());
  }
}
