package com.starter.lotto.draw;

import com.starter.lotto.constant.LottoRule;
import com.starter.lotto.domain.LottoNumbers;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

/**
 * 회차 등록·수정 요청 본문. 형식 검증은 여기서, 도메인 규칙은 LottoDraw에서 한다.
 */
public record DrawRequest(
    @NotNull @Positive Integer drawNo,
    @NotNull LocalDate drawDate,
    @NotNull @Size(min = LottoRule.NUMBERS_PER_GAME, max = LottoRule.NUMBERS_PER_GAME) List<Integer> numbers,
    @NotNull Integer bonusNumber,
    @PositiveOrZero Long firstPrizeAmount,
    @PositiveOrZero Integer firstWinnerCount) {

  public LottoDraw toDomain() {
    return new LottoDraw(drawNo, drawDate, new LottoNumbers(numbers),
        bonusNumber, firstPrizeAmount, firstWinnerCount);
  }
}
