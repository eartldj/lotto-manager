package com.starter.common.exception;

/**
 * 업무 규칙 위반을 나타내는 예외. 에러 코드에 따라 HTTP 상태가 결정된다.
 */
public class BusinessException extends RuntimeException {

  private final ErrorCode errorCode;

  public BusinessException(ErrorCode errorCode) {
    this(errorCode, errorCode.getMessage());
  }

  public BusinessException(ErrorCode errorCode, String message) {
    super(message);
    this.errorCode = errorCode;
  }

  /**
   * 원인 예외를 함께 보관한다. 파싱 실패처럼 원래 예외의 위치를 로그에서 추적해야 할 때 쓴다.
   */
  public BusinessException(ErrorCode errorCode, String message, Throwable cause) {
    super(message, cause);
    this.errorCode = errorCode;
  }

  public ErrorCode getErrorCode() {
    return errorCode;
  }
}
