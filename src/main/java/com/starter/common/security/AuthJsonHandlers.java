package com.starter.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.starter.common.api.ApiResponse;
import com.starter.common.exception.ErrorCode;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.DelegatingAuthenticationEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;

/**
 * 로그인 성공·실패와 인증 필요 응답을 ApiResponse JSON 으로 맞춘다.
 * 화면 요청은 로그인 페이지로, API 요청은 401 JSON 으로 응답한다.
 */
@Component
public class AuthJsonHandlers implements AuthenticationSuccessHandler, AuthenticationFailureHandler {

  private static final Logger log = LoggerFactory.getLogger(AuthJsonHandlers.class);

  static final String LOGIN_PAGE = "/login.html";
  static final String USERNAME_PARAM = "username";
  static final String API_PATTERN = "/api/**";
  static final String MSG_BAD_CREDENTIALS = "아이디 또는 비밀번호가 올바르지 않습니다.";
  static final String MSG_LOCKED = "로그인 시도가 너무 많습니다. 잠시 후 다시 시도하세요.";
  static final String MSG_UNAUTHORIZED = "로그인이 필요합니다.";
  private static final int STATUS_OK = 200;
  private static final int STATUS_UNAUTHORIZED = 401;

  private final ObjectMapper objectMapper;
  private final AuthProperties properties;
  private final LoginAttemptTracker attemptTracker;

  public AuthJsonHandlers(ObjectMapper objectMapper, AuthProperties properties,
      LoginAttemptTracker attemptTracker) {
    this.objectMapper = objectMapper;
    this.properties = properties;
    this.attemptTracker = attemptTracker;
  }

  @Override
  public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
      Authentication authentication) throws IOException {
    attemptTracker.recordSuccess(authentication.getName());
    writeJson(response, STATUS_OK, ApiResponse.ok(authentication.getName()));
  }

  @Override
  public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
      AuthenticationException exception) throws IOException {
    if (exception instanceof LockedException) {
      writeJson(response, STATUS_UNAUTHORIZED, ApiResponse.fail(ErrorCode.UNAUTHORIZED, MSG_LOCKED));
      return;
    }
    recordFailureIfKnownUser(request.getParameter(USERNAME_PARAM));
    writeJson(response, STATUS_UNAUTHORIZED, ApiResponse.fail(ErrorCode.UNAUTHORIZED, MSG_BAD_CREDENTIALS));
  }

  /**
   * 없는 아이디까지 집계하면 메모리가 늘어나므로 단일 계정의 실패만 센다.
   */
  private void recordFailureIfKnownUser(String username) {
    if (properties.username().equals(username)) {
      attemptTracker.recordFailure(username);
      log.warn("로그인 실패: 계정={}", username);
    }
  }

  public AuthenticationEntryPoint entryPoint() {
    LinkedHashMap<RequestMatcher, AuthenticationEntryPoint> entryPoints = new LinkedHashMap<>();
    entryPoints.put(new AntPathRequestMatcher(API_PATTERN), this::writeUnauthorized);
    DelegatingAuthenticationEntryPoint delegating = new DelegatingAuthenticationEntryPoint(entryPoints);
    delegating.setDefaultEntryPoint(new LoginUrlAuthenticationEntryPoint(LOGIN_PAGE));
    return delegating;
  }

  private void writeUnauthorized(HttpServletRequest request, HttpServletResponse response,
      AuthenticationException exception) throws IOException, ServletException {
    writeJson(response, STATUS_UNAUTHORIZED, ApiResponse.fail(ErrorCode.UNAUTHORIZED, MSG_UNAUTHORIZED));
  }

  private void writeJson(HttpServletResponse response, int status, Object body) throws IOException {
    response.setStatus(status);
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
    objectMapper.writeValue(response.getWriter(), body);
  }
}
