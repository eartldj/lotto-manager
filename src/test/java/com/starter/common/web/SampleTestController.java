package com.starter.common.web;

import com.starter.common.api.ApiResponse;
import com.starter.common.exception.BusinessException;
import com.starter.common.exception.ErrorCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 공통 응답·예외 처리를 검증하기 위한 테스트 전용 컨트롤러.
 */
@RestController
class SampleTestController {

  @GetMapping("/test-sample/ok")
  ApiResponse<String> ok() {
    return ApiResponse.ok("hello");
  }

  @GetMapping("/test-sample/business")
  void business() {
    throw new BusinessException(ErrorCode.NOT_FOUND, "회차 1001을 찾을 수 없습니다.");
  }

  @GetMapping("/test-sample/internal")
  void internal() {
    throw new IllegalStateException("db-password-is-leaked");
  }

  @PostMapping("/test-sample/validate")
  ApiResponse<String> validate(@Valid @RequestBody SampleRequest request) {
    return ApiResponse.ok(request.name());
  }

  record SampleRequest(@NotBlank(message = "이름은 필수입니다.") String name) {
  }
}
