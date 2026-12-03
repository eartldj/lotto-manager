package com.starter.lotto.recommend;

import java.util.List;

/**
 * 추천 한 번의 결과. games 는 저장된 게임 목록이며, 구매할 때 이 번호를 그대로 넘기면 된다.
 */
public record RecommendationBatch(
    int targetDrawNo,
    StrategyType strategy,
    long seed,
    List<List<Integer>> games) {
}
