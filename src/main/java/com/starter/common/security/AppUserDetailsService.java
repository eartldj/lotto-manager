package com.starter.common.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 환경변수로 받은 단일 계정을 제공한다. 비밀번호는 시작 시 해시해서 보관한다.
 */
@Service
public class AppUserDetailsService implements UserDetailsService {

  private static final String ROLE_USER = "USER";

  private final AuthProperties properties;
  private final String passwordHash;
  private final LoginAttemptTracker attemptTracker;

  public AppUserDetailsService(AuthProperties properties, PasswordEncoder passwordEncoder,
      LoginAttemptTracker attemptTracker) {
    this.properties = properties;
    this.passwordHash = passwordEncoder.encode(properties.password());
    this.attemptTracker = attemptTracker;
  }

  @Override
  public UserDetails loadUserByUsername(String username) {
    if (!properties.username().equals(username)) {
      throw new UsernameNotFoundException(username);
    }
    return User.withUsername(username)
        .password(passwordHash)
        .roles(ROLE_USER)
        .accountLocked(attemptTracker.isLocked(username))
        .build();
  }
}
