package com.starter.common.web;

import static com.starter.common.constant.TraceConstants.GENERATED_TRACE_ID_LENGTH;
import static com.starter.common.constant.TraceConstants.HEADER_TRACE_ID;
import static com.starter.common.constant.TraceConstants.MDC_TRACE_ID;
import static com.starter.common.constant.TraceConstants.VALID_TRACE_ID_PATTERN;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 요청마다 traceId를 정하고 MDC와 응답 헤더에 넣는다.
 * 로그 한 줄을 요청 단위로 묶어서 추적할 수 있게 한다.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    String traceId = resolveTraceId(request.getHeader(HEADER_TRACE_ID));
    MDC.put(MDC_TRACE_ID, traceId);
    response.setHeader(HEADER_TRACE_ID, traceId);
    try {
      chain.doFilter(request, response);
    } finally {
      // 스레드 풀에서 값이 다음 요청으로 새지 않도록 반드시 정리한다.
      MDC.remove(MDC_TRACE_ID);
    }
  }

  private String resolveTraceId(String incoming) {
    if (incoming != null && incoming.matches(VALID_TRACE_ID_PATTERN)) {
      return incoming;
    }
    return UUID.randomUUID().toString().replace("-", "").substring(0, GENERATED_TRACE_ID_LENGTH);
  }
}
