package com.starter.lotto.stats;

import com.starter.lotto.constant.LottoRule;
import com.starter.lotto.draw.LottoDraw;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 회차별 당첨 번호의 분포. 홀수 개수, 구간(10 단위), 번호 합계를 본다.
 */
public record DrawDistribution(
    Map<Integer, Integer> oddCountHistogram,
    Map<String, Integer> rangeHistogram,
    int sumMin,
    int sumMax,
    double sumAverage) {

  private static final int RANGE_SIZE = 10;
  private static final String RANGE_LABEL = "%d-%d";

  public static DrawDistribution of(List<LottoDraw> draws) {
    Map<Integer, Integer> odd = new LinkedHashMap<>();
    for (int oddCount = 0; oddCount <= LottoRule.NUMBERS_PER_GAME; oddCount++) {
      odd.put(oddCount, 0);
    }
    Map<String, Integer> range = emptyRangeHistogram();
    List<Integer> sums = draws.stream().map(DrawDistribution::sumOf).toList();

    for (LottoDraw draw : draws) {
      odd.merge(oddCountOf(draw), 1, Integer::sum);
      draw.numbers().values().forEach(n -> range.merge(rangeLabel(n), 1, Integer::sum));
    }
    return new DrawDistribution(odd, range,
        sums.stream().mapToInt(Integer::intValue).min().orElse(0),
        sums.stream().mapToInt(Integer::intValue).max().orElse(0),
        sums.stream().mapToInt(Integer::intValue).average().orElse(0));
  }

  private static int sumOf(LottoDraw draw) {
    return draw.numbers().values().stream().mapToInt(Integer::intValue).sum();
  }

  private static int oddCountOf(LottoDraw draw) {
    return (int) draw.numbers().values().stream().filter(n -> n % 2 == 1).count();
  }

  private static Map<String, Integer> emptyRangeHistogram() {
    Map<String, Integer> range = new LinkedHashMap<>();
    for (int start = LottoRule.MIN_NUMBER; start <= LottoRule.MAX_NUMBER; start += RANGE_SIZE) {
      range.put(rangeLabel(start), 0);
    }
    return range;
  }

  private static String rangeLabel(int number) {
    int start = ((number - LottoRule.MIN_NUMBER) / RANGE_SIZE) * RANGE_SIZE + LottoRule.MIN_NUMBER;
    int end = Math.min(start + RANGE_SIZE - 1, LottoRule.MAX_NUMBER);
    return String.format(RANGE_LABEL, start, end);
  }
}
