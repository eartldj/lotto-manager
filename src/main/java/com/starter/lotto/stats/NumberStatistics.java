package com.starter.lotto.stats;

import com.starter.lotto.constant.LottoRule;
import com.starter.lotto.draw.LottoDraw;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

/**
 * 번호 1~45 각각의 출현 통계. 전체 출현 횟수, 최근 N회 출현 횟수, 미출현 기간(gap)을 보관한다.
 * 보너스 번호는 당첨 번호 통계에 넣지 않는다.
 */
public final class NumberStatistics {

  private final int totalDraws;
  private final int window;
  private final int[] frequency;
  private final int[] recentFrequency;
  private final int[] gap;

  private NumberStatistics(int totalDraws, int window, int[] frequency, int[] recentFrequency, int[] gap) {
    this.totalDraws = totalDraws;
    this.window = window;
    this.frequency = frequency;
    this.recentFrequency = recentFrequency;
    this.gap = gap;
  }

  /**
   * @param drawsNewestFirst 최신 회차가 앞에 오도록 정렬된 회차 목록
   * @param window           최근 흐름으로 볼 회차 수
   */
  public static NumberStatistics of(List<LottoDraw> drawsNewestFirst, int window) {
    int size = LottoRule.MAX_NUMBER + 1;
    int[] frequency = new int[size];
    int[] recent = new int[size];
    int[] gap = new int[size];
    boolean[] seen = new boolean[size];
    Arrays.fill(gap, drawsNewestFirst.size());

    for (int i = 0; i < drawsNewestFirst.size(); i++) {
      for (int number : drawsNewestFirst.get(i).numbers().values()) {
        frequency[number]++;
        if (i < window) {
          recent[number]++;
        }
        if (!seen[number]) {
          seen[number] = true;
          gap[number] = i;
        }
      }
    }
    return new NumberStatistics(drawsNewestFirst.size(), window, frequency, recent, gap);
  }

  public int totalDraws() {
    return totalDraws;
  }

  public int window() {
    return window;
  }

  public int frequency(int number) {
    return frequency[number];
  }

  public int recentFrequency(int number) {
    return recentFrequency[number];
  }

  /**
   * 마지막으로 나온 뒤 지난 회차 수. 0이면 최신 회차에 나온 번호다. 한 번도 안 나왔으면 전체 회차 수다.
   */
  public int gap(int number) {
    return gap[number];
  }

  /**
   * 최근 흐름에서 많이 나온 번호 순. 동률이면 번호가 작은 순.
   */
  public List<Integer> hottest(int count) {
    return allNumbers().stream()
        .sorted(Comparator.comparingInt((Integer n) -> recentFrequency[n]).reversed().thenComparingInt(n -> n))
        .limit(count)
        .toList();
  }

  /**
   * 가장 오래 나오지 않은 번호 순(gap 큰 순). 동률이면 번호가 작은 순.
   */
  public List<Integer> coldest(int count) {
    return allNumbers().stream()
        .sorted(Comparator.comparingInt((Integer n) -> gap[n]).reversed().thenComparingInt(n -> n))
        .limit(count)
        .toList();
  }

  public List<Integer> allNumbers() {
    return IntStream.rangeClosed(LottoRule.MIN_NUMBER, LottoRule.MAX_NUMBER).boxed().toList();
  }
}
