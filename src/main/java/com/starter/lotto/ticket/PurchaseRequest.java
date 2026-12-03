package com.starter.lotto.ticket;

import com.starter.lotto.constant.LottoRule;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

/**
 * 구매 등록 요청. 게임 하나의 번호 검증은 LottoNumbers 가 맡는다.
 */
public record PurchaseRequest(
    @NotNull @Positive Integer drawNo,
    @NotNull LocalDate purchaseDate,
    @NotEmpty @Size(max = LottoRule.MAX_GAMES_PER_TICKET) List<List<Integer>> games,
    /** 생략하면 직접 입력(MANUAL)으로 본다. 추천 번호를 구매할 때는 RECOMMEND 를 보낸다. */
    TicketSource source) {
}
