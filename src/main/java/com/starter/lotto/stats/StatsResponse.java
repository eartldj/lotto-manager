package com.starter.lotto.stats;

import com.starter.lotto.constant.LottoRule;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * 통계 조회 응답. 번호별 수치, 강조 번호(핫·콜드), 분포를 담는다.
 */
public record StatsResponse(
    int totalDraws,
    int recentWindow,
    List<NumberStat> numbers,
    List<Integer> hot,
    List<Integer> cold,
    Map<Integer, Integer> oddCountHistogram,
    Map<String, Integer> rangeHistogram,
    int sumMin,
    int sumMax,
    double sumAverage) {

  private static final int HIGHLIGHT_COUNT = LottoRule.NUMBERS_PER_GAME;

  public static StatsResponse of(NumberStatistics stats, DrawDistribution distribution) {
    List<NumberStat> numbers = IntStream.rangeClosed(LottoRule.MIN_NUMBER, LottoRule.MAX_NUMBER)
        .mapToObj(n -> new NumberStat(n, stats.frequency(n), stats.recentFrequency(n), stats.gap(n)))
        .toList();
    return new StatsResponse(
        stats.totalDraws(),
        stats.window(),
        numbers,
        stats.hottest(HIGHLIGHT_COUNT),
        stats.coldest(HIGHLIGHT_COUNT),
        distribution.oddCountHistogram(),
        distribution.rangeHistogram(),
        distribution.sumMin(),
        distribution.sumMax(),
        distribution.sumAverage());
  }

  /**
   * 번호 하나의 수치. gap 은 마지막 출현 이후 지난 회차 수다.
   */
  public record NumberStat(int number, int frequency, int recentFrequency, int gap) {
  }
}
