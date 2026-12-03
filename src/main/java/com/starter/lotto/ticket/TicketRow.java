package com.starter.lotto.ticket;

import java.time.LocalDate;

/**
 * lotto_ticket 테이블의 한 행. 자동 증가 ID를 INSERT 후 돌려받아야 하므로 가변 객체로 둔다.
 */
public class TicketRow {

  private Long id;
  private int drawNo;
  private String sourceType;
  private LocalDate purchaseDate;
  private int amount;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public int getDrawNo() {
    return drawNo;
  }

  public void setDrawNo(int drawNo) {
    this.drawNo = drawNo;
  }

  public String getSourceType() {
    return sourceType;
  }

  public void setSourceType(String sourceType) {
    this.sourceType = sourceType;
  }

  public LocalDate getPurchaseDate() {
    return purchaseDate;
  }

  public void setPurchaseDate(LocalDate purchaseDate) {
    this.purchaseDate = purchaseDate;
  }

  public int getAmount() {
    return amount;
  }

  public void setAmount(int amount) {
    this.amount = amount;
  }
}
