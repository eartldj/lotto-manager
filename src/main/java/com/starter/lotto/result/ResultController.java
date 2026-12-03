package com.starter.lotto.result;

import com.starter.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/draws/{drawNo}/result")
public class ResultController {

  private final ResultService resultService;

  public ResultController(ResultService resultService) {
    this.resultService = resultService;
  }

  @GetMapping
  public ApiResponse<ResultSummary> summary(@PathVariable int drawNo) {
    return ApiResponse.ok(resultService.summarize(drawNo));
  }
}
