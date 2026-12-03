package com.starter.common.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.springframework.boot.test.autoconfigure.web.servlet.MockMvcBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 기존 화면·API 테스트가 로그인과 CSRF 토큰을 매번 붙이지 않도록, 모든 MockMvc 요청에 기본값을 넣는다.
 * 인증 자체를 검증하는 테스트는 MockMvc 를 직접 만들어 이 기본값을 쓰지 않는다.
 */
@Configuration
public class DefaultAuthenticatedMockMvcConfig {

  static final String TEST_USERNAME = "test-admin";

  @Bean
  MockMvcBuilderCustomizer defaultAuthenticatedRequests() {
    return builder -> builder.defaultRequest(get("/").with(user(TEST_USERNAME)).with(csrf()));
  }
}
