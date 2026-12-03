package com.starter.lotto.draw;

import com.starter.common.exception.BusinessException;
import com.starter.common.exception.ErrorCode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * 당첨번호 CSV 파서.
 * 열 순서: 회차,날짜(yyyy-MM-dd),n1,n2,n3,n4,n5,n6,보너스,1등 당첨금(선택),1등 당첨자 수(선택)
 * 첫 행이 헤더(숫자가 아닌 첫 칸)이면 건너뛴다. 빈 줄은 무시한다.
 */
public final class CsvDrawParser {

  private static final String DELIMITER = ",";
  private static final String UTF8_BOM = "﻿";
  private static final String DIGITS_PATTERN = "\\d+";
  private static final int MAX_ROWS = 1000;
  private static final int REQUIRED_COLUMNS = 9;
  private static final int MAX_COLUMNS = 11;
  private static final int COL_DRAW_NO = 0;
  private static final int COL_DATE = 1;
  private static final int COL_NUMBERS_START = 2;
  private static final int COUNT_NUMBERS = 6;
  private static final int COL_BONUS = 8;
  private static final int COL_FIRST_PRIZE = 9;
  private static final int COL_FIRST_WINNER = 10;

  private static final String MSG_COLUMNS = "%d행: 열 개수가 %d~%d개여야 합니다.";
  private static final String MSG_FORMAT = "%d행: 값 형식이 올바르지 않습니다.";
  private static final String MSG_TOO_MANY_ROWS = "CSV 데이터는 최대 %d행까지 가능합니다.";

  private CsvDrawParser() {
  }

  public static List<DrawRequest> parse(String content) {
    List<String> lines = dataLines(content);
    if (lines.size() > MAX_ROWS) {
      throw new BusinessException(ErrorCode.INVALID_INPUT, String.format(MSG_TOO_MANY_ROWS, MAX_ROWS));
    }
    List<DrawRequest> requests = new ArrayList<>();
    for (int i = 0; i < lines.size(); i++) {
      requests.add(toRequest(lines.get(i), i + 1));
    }
    return requests;
  }

  private static List<String> dataLines(String content) {
    List<String> lines = content.replace(UTF8_BOM, "").lines()
        .map(String::strip)
        .filter(line -> !line.isEmpty())
        .toList();
    if (!lines.isEmpty() && isHeader(lines.get(0))) {
      return lines.subList(1, lines.size());
    }
    return lines;
  }

  private static boolean isHeader(String firstLine) {
    String firstCell = firstLine.split(DELIMITER, -1)[COL_DRAW_NO].strip();
    return !firstCell.matches(DIGITS_PATTERN);
  }

  private static DrawRequest toRequest(String line, int rowNo) {
    String[] cells = line.split(DELIMITER, -1);
    validateColumnCount(cells.length, rowNo);
    try {
      return new DrawRequest(
          Integer.valueOf(cells[COL_DRAW_NO].strip()),
          LocalDate.parse(cells[COL_DATE].strip()),
          parseNumbers(cells),
          Integer.valueOf(cells[COL_BONUS].strip()),
          optionalLong(cells, COL_FIRST_PRIZE),
          optionalInt(cells, COL_FIRST_WINNER));
    } catch (NumberFormatException | DateTimeParseException e) {
      throw new BusinessException(ErrorCode.INVALID_INPUT, String.format(MSG_FORMAT, rowNo), e);
    }
  }

  private static void validateColumnCount(int count, int rowNo) {
    if (count < REQUIRED_COLUMNS || count > MAX_COLUMNS) {
      throw new BusinessException(ErrorCode.INVALID_INPUT,
          String.format(MSG_COLUMNS, rowNo, REQUIRED_COLUMNS, MAX_COLUMNS));
    }
  }

  private static List<Integer> parseNumbers(String[] cells) {
    List<Integer> numbers = new ArrayList<>();
    for (int i = 0; i < COUNT_NUMBERS; i++) {
      numbers.add(Integer.valueOf(cells[COL_NUMBERS_START + i].strip()));
    }
    return numbers;
  }

  private static Long optionalLong(String[] cells, int index) {
    String value = cellOrEmpty(cells, index);
    return value.isEmpty() ? null : Long.valueOf(value);
  }

  private static Integer optionalInt(String[] cells, int index) {
    String value = cellOrEmpty(cells, index);
    return value.isEmpty() ? null : Integer.valueOf(value);
  }

  private static String cellOrEmpty(String[] cells, int index) {
    return index < cells.length ? cells[index].strip() : "";
  }
}
