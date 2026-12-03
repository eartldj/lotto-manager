package com.starter.lotto.draw;

import com.starter.common.exception.BusinessException;
import com.starter.common.exception.ErrorCode;
import com.starter.lotto.constant.LottoRule;
import com.starter.lotto.domain.LottoNumbers;
import java.time.LocalDate;

/**
 * 회차별 당첨 결과 도메인 객체. 생성 시점에 규칙을 검증한다.
 */
public record LottoDraw(
    int drawNo,
    LocalDate drawDate,
    LottoNumbers numbers,
    int bonusNumber,
    Long firstPrizeAmount,
    Integer firstWinnerCount) {

  private static final String MSG_DRAW_NO = "회차 번호는 1 이상이어야 합니다: %d";
  private static final String MSG_REQUIRED = "필수 값이 비어 있습니다: %s";
  private static final String MSG_BONUS = "보너스 번호는 당첨 번호와 겹치지 않아야 하며 범위 내여야 합니다: %d";
  private static final String MSG_NEGATIVE = "음수일 수 없습니다: %s";

  public LottoDraw {
    validateDrawNo(drawNo);
    validateRequired(drawDate, numbers);
    validateBonus(bonusNumber, numbers);
    validateNonNegative(firstPrizeAmount, firstWinnerCount);
  }

  private static void validateDrawNo(int drawNo) {
    if (drawNo <= 0) {
      throw invalid(String.format(MSG_DRAW_NO, drawNo));
    }
  }

  private static void validateRequired(LocalDate drawDate, LottoNumbers numbers) {
    if (drawDate == null) {
      throw invalid(String.format(MSG_REQUIRED, "drawDate"));
    }
    if (numbers == null) {
      throw invalid(String.format(MSG_REQUIRED, "numbers"));
    }
  }

  private static void validateBonus(int bonusNumber, LottoNumbers numbers) {
    boolean inRange = bonusNumber >= LottoRule.MIN_NUMBER && bonusNumber <= LottoRule.MAX_NUMBER;
    if (!inRange || numbers.contains(bonusNumber)) {
      throw invalid(String.format(MSG_BONUS, bonusNumber));
    }
  }

  private static void validateNonNegative(Long firstPrizeAmount, Integer firstWinnerCount) {
    if (firstPrizeAmount != null && firstPrizeAmount < 0) {
      throw invalid(String.format(MSG_NEGATIVE, "firstPrizeAmount"));
    }
    if (firstWinnerCount != null && firstWinnerCount < 0) {
      throw invalid(String.format(MSG_NEGATIVE, "firstWinnerCount"));
    }
  }

  private static BusinessException invalid(String message) {
    return new BusinessException(ErrorCode.INVALID_INPUT, message);
  }
}
