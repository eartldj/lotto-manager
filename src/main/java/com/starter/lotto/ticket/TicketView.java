package com.starter.lotto.ticket;

import java.time.LocalDate;
import java.util.List;

/**
 * 구매 이력 응답 본문. 티켓 한 장과 그 안의 게임 목록을 담는다.
 */
public record TicketView(
    long id,
    int drawNo,
    String sourceType,
    LocalDate purchaseDate,
    int amount,
    List<GameView> games) {

  /**
   * 게임 한 줄. rank 는 등수 이름(FIRST, NONE 등)이고, 아직 판정 전이면 null 이다.
   */
  public record GameView(int lineNo, List<Integer> numbers, String rank) {
  }
}
