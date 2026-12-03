package com.starter.common.api;

import com.starter.common.exception.ErrorCode;

/**
 * 모든 API 응답의 공통 포맷.
 * 성공/실패 여부와 코드, 메시지, 데이터를 같은 구조로 내려준다.
 */
public record ApiResponse<T>(boolean success, String code, String message, T data) {

  private static final String SUCCESS_CODE = "OK";
  private static final String SUCCESS_MESSAGE = "정상 처리되었습니다.";

  public static <T> ApiResponse<T> ok(T data) {
    return new ApiResponse<>(true, SUCCESS_CODE, SUCCESS_MESSAGE, data);
  }

  public static ApiResponse<Void> fail(ErrorCode errorCode, String message) {
    return new ApiResponse<>(false, errorCode.name(), message, null);
  }
}
