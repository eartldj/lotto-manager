package com.starter.lotto.result;

import com.starter.lotto.constant.PrizeRank;
import java.util.Map;

/**
 * 회차별 당첨 요약. 등수별 게임 수, 전체 게임 수, 구매 금액 합계를 담는다.
 * 당첨금 합계는 등수별 금액 규칙이 정해진 뒤 추가한다.
 */
public record ResultSummary(
    int drawNo,
    long gameCount,
    long totalAmount,
    Map<PrizeRank, Long> rankCounts) {
}
