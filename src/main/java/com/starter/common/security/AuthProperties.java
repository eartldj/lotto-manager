package com.starter.common.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * 단일 사용자 로그인 계정. 값은 환경변수(APP_ADMIN_USERNAME, APP_ADMIN_PASSWORD)로만 받는다.
 */
@Validated
@ConfigurationProperties(prefix = "app.auth")
public record AuthProperties(
    @NotBlank String username,
    @NotBlank @Size(min = AuthProperties.MIN_PASSWORD_LENGTH) String password) {

  public static final int MIN_PASSWORD_LENGTH = 12;
}
