package com.starter.lotto.recommend;

import com.starter.lotto.constant.LottoRule;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * 추천 요청. targetDrawNo 를 생략하면 다음 회차를 대상으로 한다.
 * seed 를 생략하면 새로 정하고 응답에 돌려준다. 같은 seed 와 같은 통계면 같은 번호가 나온다.
 */
public record RecommendRequest(
    @NotNull StrategyType strategy,
    @NotNull @Min(1) @Max(LottoRule.MAX_GAMES_PER_TICKET) Integer gameCount,
    @Positive Integer targetDrawNo,
    Long seed) {
}
