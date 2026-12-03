package com.starter.lotto.recommend;

/**
 * lotto_recommendation 테이블의 한 행(추천 게임 한 줄).
 */
public record RecommendationRow(
    Long id,
    int targetDrawNo,
    String strategy,
    int n1,
    int n2,
    int n3,
    int n4,
    int n5,
    int n6) {
}
