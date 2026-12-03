package com.starter.lotto.stats;

import com.starter.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

  private final StatsService statsService;

  public StatsController(StatsService statsService) {
    this.statsService = statsService;
  }

  @GetMapping
  public ApiResponse<StatsResponse> summary(@RequestParam(required = false) Integer window) {
    return ApiResponse.ok(statsService.summarize(window));
  }
}
