package com.starter.common.constant;

/**
 * 요청 추적(traceId)에 쓰는 상수 모음.
 */
public final class TraceConstants {

  public static final String HEADER_TRACE_ID = "X-Trace-Id";
  public static final String MDC_TRACE_ID = "traceId";

  /**
   * 클라이언트가 보낸 traceId는 신뢰하지 않으므로 길이와 문자 집합을 제한한다.
   * 허용하지 않는 값이면 새로 발급하며, 로그 줄바꿈 등 로그 위조를 막는 목적이다.
   */
  public static final String VALID_TRACE_ID_PATTERN = "^[A-Za-z0-9-]{1,64}$";
  public static final int GENERATED_TRACE_ID_LENGTH = 32;

  private TraceConstants() {
  }
}
