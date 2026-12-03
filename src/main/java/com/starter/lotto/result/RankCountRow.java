package com.starter.lotto.result;

/**
 * 등수별 게임 수 집계 한 행.
 */
public record RankCountRow(int prizeRank, long count) {
}
