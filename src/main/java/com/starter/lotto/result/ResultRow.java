package com.starter.lotto.result;

/**
 * lotto_result 에 저장할 한 게임의 판정 결과. 보너스 일치는 DB 규칙에 맞춰 0/1 로 둔다.
 */
public record ResultRow(long lineId, int drawNo, int matchCount, int bonusMatched, int prizeRank) {
}
