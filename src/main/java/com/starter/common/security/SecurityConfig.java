package com.starter.common.security;

import java.time.Clock;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

/**
 * 보안 설정: 폼 로그인, CSRF, 인증 필요 경로, 보안 헤더.
 */
@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(AuthProperties.class)
public class SecurityConfig {

  static final String LOGIN_PROCESSING_URL = "/login";
  static final String LOGOUT_URL = "/logout";
  static final String LOGOUT_SUCCESS_URL = "/login.html?logout";
  static final String SESSION_COOKIE = "JSESSIONID";
  static final String[] PUBLIC_PATHS = {
    AuthJsonHandlers.LOGIN_PAGE, "/css/**", "/js/**", "/webjars/**", "/favicon.ico", "/error"
  };
  // 인라인 style 속성은 막지 않는다: jQuery .css() 로 막대 그래프 너비를 지정하기 위함
  static final String CONTENT_SECURITY_POLICY = "default-src 'self'; script-src 'self'; "
      + "style-src 'self' 'unsafe-inline'; img-src 'self' data:; frame-ancestors 'none'; "
      + "base-uri 'self'; form-action 'self'";

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthJsonHandlers handlers) throws Exception {
    return http
        .authorizeHttpRequests(auth -> auth
            .requestMatchers(PUBLIC_PATHS).permitAll()
            .anyRequest().authenticated())
        .formLogin(form -> form
            .loginPage(AuthJsonHandlers.LOGIN_PAGE)
            .loginProcessingUrl(LOGIN_PROCESSING_URL)
            .successHandler(handlers)
            .failureHandler(handlers)
            .permitAll())
        .logout(logout -> logout
            .logoutUrl(LOGOUT_URL)
            .logoutSuccessUrl(LOGOUT_SUCCESS_URL)
            .deleteCookies(SESSION_COOKIE)
            .permitAll())
        .exceptionHandling(ex -> ex.authenticationEntryPoint(handlers.entryPoint()))
        .csrf(csrf -> csrf
            .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
            .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
        .addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class)
        .headers(headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives(CONTENT_SECURITY_POLICY)))
        .build();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public LoginAttemptTracker loginAttemptTracker() {
    return new LoginAttemptTracker(Clock.systemDefaultZone(),
        LoginAttemptTracker.DEFAULT_MAX_FAILURES, LoginAttemptTracker.DEFAULT_LOCK_DURATION);
  }
}
