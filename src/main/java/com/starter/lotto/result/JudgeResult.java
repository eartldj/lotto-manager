package com.starter.lotto.result;

import com.starter.lotto.constant.PrizeRank;

/**
 * 한 게임의 판정 결과. 일치 개수, 보너스 일치 여부, 등수를 담는다.
 */
public record JudgeResult(int matchCount, boolean bonusMatched, PrizeRank rank) {
}
