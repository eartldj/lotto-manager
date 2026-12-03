package com.starter.lotto.recommend;

import java.util.List;

/**
 * 저장된 추천 이력 한 게임.
 */
public record RecommendationView(long id, int targetDrawNo, String strategy, List<Integer> numbers) {
}
