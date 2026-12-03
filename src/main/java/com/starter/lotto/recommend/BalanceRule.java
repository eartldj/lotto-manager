package com.starter.lotto.recommend;

import com.starter.lotto.domain.LottoNumbers;
import java.util.List;

/**
 * 균형 규칙. 과거 당첨 번호의 분포에서 흔한 범위를 기준으로 잡았다.
 * - 홀수 개수: 2~4개
 * - 합계: 100~175
 * - 연속 번호: 3개 이상 이어지지 않음
 */
public final class BalanceRule {

  private static final int ODD_MIN = 2;
  private static final int ODD_MAX = 4;
  private static final int SUM_MIN = 100;
  private static final int SUM_MAX = 175;
  private static final int MAX_CONSECUTIVE = 2;

  private BalanceRule() {
  }

  public static boolean accepts(LottoNumbers game) {
    List<Integer> values = game.values();
    int odd = (int) values.stream().filter(n -> n % 2 == 1).count();
    int sum = values.stream().mapToInt(Integer::intValue).sum();
    return odd >= ODD_MIN && odd <= ODD_MAX
        && sum >= SUM_MIN && sum <= SUM_MAX
        && longestRun(values) <= MAX_CONSECUTIVE;
  }

  /**
   * 오름차순 번호에서 가장 길게 이어진 연속 구간의 길이.
   */
  static int longestRun(List<Integer> sorted) {
    int longest = 1;
    int run = 1;
    for (int i = 1; i < sorted.size(); i++) {
      run = sorted.get(i) == sorted.get(i - 1) + 1 ? run + 1 : 1;
      longest = Math.max(longest, run);
    }
    return longest;
  }
}
