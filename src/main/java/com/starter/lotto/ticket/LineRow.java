package com.starter.lotto.ticket;

/**
 * lotto_ticket_line 에 INSERT 할 한 게임.
 */
public record LineRow(long ticketId, int lineNo, int n1, int n2, int n3, int n4, int n5, int n6) {
}
