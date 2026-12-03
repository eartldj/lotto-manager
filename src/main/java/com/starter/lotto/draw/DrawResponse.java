package com.starter.lotto.draw;

import java.time.LocalDate;
import java.util.List;

/**
 * 회차 응답 본문. 도메인 객체를 그대로 노출하지 않고 필요한 필드만 평탄하게 내려준다.
 */
public record DrawResponse(
    int drawNo,
    LocalDate drawDate,
    List<Integer> numbers,
    int bonusNumber,
    Long firstPrizeAmount,
    Integer firstWinnerCount) {

  public static DrawResponse from(LottoDraw draw) {
    return new DrawResponse(draw.drawNo(), draw.drawDate(), draw.numbers().values(),
        draw.bonusNumber(), draw.firstPrizeAmount(), draw.firstWinnerCount());
  }
}
