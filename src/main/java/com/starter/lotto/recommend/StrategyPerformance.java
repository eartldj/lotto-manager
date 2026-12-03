package com.starter.lotto.recommend;

import com.starter.lotto.constant.PrizeRank;
import java.util.Map;

/**
 * 전략별 적중 성과. 대상 회차가 등록되어 판정된 추천 게임만 센다.
 */
public record StrategyPerformance(
    String strategy,
    long gameCount,
    Map<PrizeRank, Long> rankCounts) {
}
