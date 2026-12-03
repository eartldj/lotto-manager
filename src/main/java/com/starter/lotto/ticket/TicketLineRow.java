package com.starter.lotto.ticket;

import java.time.LocalDate;

/**
 * 티켓·게임·판정 결과를 조인한 한 행. prizeRank 가 null 이면 아직 판정되지 않은 게임이다.
 */
public record TicketLineRow(
    long ticketId,
    String sourceType,
    LocalDate purchaseDate,
    int amount,
    int drawNo,
    long lineId,
    int lineNo,
    int n1,
    int n2,
    int n3,
    int n4,
    int n5,
    int n6,
    Integer prizeRank) {
}
