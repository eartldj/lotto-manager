package com.starter.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

/**
 * 애플리케이션 전역 에러 코드. 응답의 code 값은 이 Enum 이름을 그대로 사용한다.
 */
public enum ErrorCode {

  INVALID_INPUT(HttpStatus.BAD_REQUEST, "잘못된 입력입니다."),
  NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 리소스를 찾을 수 없습니다."),
  METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "허용되지 않은 HTTP 메서드입니다."),
  UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "지원하지 않는 미디어 타입입니다."),
  UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
  FORBIDDEN(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),
  DUPLICATE_RESOURCE(HttpStatus.CONFLICT, "이미 존재하는 데이터입니다."),
  INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다.");

  private final HttpStatus status;
  private final String message;

  ErrorCode(HttpStatus status, String message) {
    this.status = status;
    this.message = message;
  }

  public HttpStatus getStatus() {
    return status;
  }

  public String getMessage() {
    return message;
  }

  /**
   * HTTP 상태 코드에 대응하는 에러 코드를 찾는다. 대응하는 값이 없으면 5xx는 내부 오류, 그 외는 잘못된 입력으로 본다.
   */
  public static ErrorCode fromStatus(HttpStatusCode statusCode) {
    for (ErrorCode errorCode : values()) {
      if (errorCode.status.value() == statusCode.value()) {
        return errorCode;
      }
    }
    return statusCode.is5xxServerError() ? INTERNAL_ERROR : INVALID_INPUT;
  }
}
