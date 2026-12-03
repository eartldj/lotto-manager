package com.starter.lotto.draw;

import java.time.LocalDate;

/**
 * lotto_draw 테이블의 한 행. DB 컬럼 구조를 그대로 옮긴 값 객체다.
 * 도메인 규칙(번호 정렬, 보너스 검증 등)은 서비스 계층에서 다룬다.
 */
public record LottoDrawRow(
    int drawNo,
    LocalDate drawDate,
    int n1,
    int n2,
    int n3,
    int n4,
    int n5,
    int n6,
    int bonusNumber,
    Long firstPrizeAmount,
    Integer firstWinnerCount) {
}
