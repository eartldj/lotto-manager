package com.starter.lotto.ticket;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TicketMapper {

  int insertTicket(TicketRow row);

  int insertLine(LineRow row);

  TicketRow findTicketById(long id);

  List<TicketLineRow> findLinesByDrawNo(int drawNo);

  int deleteTicket(long id);

  long sumAmountByDrawNo(int drawNo);
}
