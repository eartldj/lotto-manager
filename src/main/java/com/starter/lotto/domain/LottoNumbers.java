package com.starter.lotto.domain;

import com.starter.common.exception.BusinessException;
import com.starter.common.exception.ErrorCode;
import com.starter.lotto.constant.LottoRule;
import java.util.List;
import java.util.Objects;

/**
 * 한 게임의 번호 6개. 생성 시점에 검증하고 항상 오름차순으로 보관한다.
 * 정렬된 상태를 기준으로 두어야 DB 제약(n1 &lt; n2 &lt; ...)과 같은 규칙을 따른다.
 */
public record LottoNumbers(List<Integer> values) {

  private static final String MSG_COUNT = "로또 번호는 %d개여야 합니다.";
  private static final String MSG_NULL = "번호에 빈 값이 포함되어 있습니다.";
  private static final String MSG_RANGE = "번호는 %d~%d 사이여야 합니다: %d";
  private static final String MSG_DUPLICATE = "중복된 번호가 있습니다.";

  public LottoNumbers {
    values = normalize(values);
  }

  public boolean contains(int number) {
    return values.contains(number);
  }

  public int matchCount(LottoNumbers other) {
    return (int) values.stream().filter(other::contains).count();
  }

  private static List<Integer> normalize(List<Integer> raw) {
    validateNotNull(raw);
    List<Integer> sorted = raw.stream().sorted().toList();
    validateRange(sorted);
    validateDistinct(sorted);
    return sorted;
  }

  private static void validateNotNull(List<Integer> raw) {
    if (raw == null || raw.size() != LottoRule.NUMBERS_PER_GAME) {
      throw invalid(String.format(MSG_COUNT, LottoRule.NUMBERS_PER_GAME));
    }
    if (raw.stream().anyMatch(Objects::isNull)) {
      throw invalid(MSG_NULL);
    }
  }

  private static void validateRange(List<Integer> sorted) {
    for (int number : sorted) {
      if (number < LottoRule.MIN_NUMBER || number > LottoRule.MAX_NUMBER) {
        throw invalid(String.format(MSG_RANGE, LottoRule.MIN_NUMBER, LottoRule.MAX_NUMBER, number));
      }
    }
  }

  private static void validateDistinct(List<Integer> sorted) {
    if (sorted.stream().distinct().count() != sorted.size()) {
      throw invalid(MSG_DUPLICATE);
    }
  }

  private static BusinessException invalid(String message) {
    return new BusinessException(ErrorCode.INVALID_INPUT, message);
  }
}
