package com.starter.lotto.constant;

import java.util.Arrays;

/**
 * 당첨 등수. 판정 조건(일치 개수, 보너스 필요 여부)을 등수 옆에 둔다.
 * DB에는 rank 숫자(0=낙첨)로 저장한다.
 */
public enum PrizeRank {

  FIRST(1, 6, false),
  SECOND(2, 5, true),
  THIRD(3, 5, false),
  FOURTH(4, 4, false),
  FIFTH(5, 3, false),
  NONE(0, 0, false);

  private final int rank;
  private final int requiredMatchCount;
  private final boolean bonusRequired;

  PrizeRank(int rank, int requiredMatchCount, boolean bonusRequired) {
    this.rank = rank;
    this.requiredMatchCount = requiredMatchCount;
    this.bonusRequired = bonusRequired;
  }

  public int getRank() {
    return rank;
  }

  /**
   * 일치 개수와 보너스 일치 여부로 등수를 정한다. 위 등수부터 순서대로 검사한다.
   */
  public static PrizeRank judge(int matchCount, boolean bonusMatched) {
    return Arrays.stream(values())
        .filter(prizeRank -> prizeRank != NONE)
        .filter(prizeRank -> prizeRank.accepts(matchCount, bonusMatched))
        .findFirst()
        .orElse(NONE);
  }

  public static PrizeRank fromRank(int rank) {
    return Arrays.stream(values())
        .filter(prizeRank -> prizeRank.rank == rank)
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("알 수 없는 등수 값입니다: " + rank));
  }

  private boolean accepts(int matchCount, boolean bonusMatched) {
    return requiredMatchCount == matchCount && (!bonusRequired || bonusMatched);
  }
}
