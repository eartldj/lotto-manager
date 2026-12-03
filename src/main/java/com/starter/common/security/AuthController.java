package com.starter.common.security;

import com.starter.common.api.ApiResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 현재 로그인한 사용자 정보. 로그인하지 않았으면 보안 필터가 401 을 돌려준다.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

  @GetMapping("/me")
  public ApiResponse<CurrentUser> me(@AuthenticationPrincipal UserDetails user) {
    return ApiResponse.ok(new CurrentUser(user.getUsername()));
  }

  public record CurrentUser(String username) {
  }
}
