package com.starter.lotto.recommend;

import com.starter.common.api.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendController {

  private final RecommendService recommendService;

  public RecommendController(RecommendService recommendService) {
    this.recommendService = recommendService;
  }

  @PostMapping
  public ResponseEntity<ApiResponse<RecommendationBatch>> recommend(@Valid @RequestBody RecommendRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(recommendService.recommend(request)));
  }

  @GetMapping
  public ApiResponse<List<RecommendationView>> history(@RequestParam int targetDrawNo) {
    return ApiResponse.ok(recommendService.history(targetDrawNo));
  }

  @GetMapping("/performance")
  public ApiResponse<List<StrategyPerformance>> performance() {
    return ApiResponse.ok(recommendService.performance());
  }
}
