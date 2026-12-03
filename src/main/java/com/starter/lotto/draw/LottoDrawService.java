package com.starter.lotto.draw;

import com.starter.common.exception.BusinessException;
import com.starter.common.exception.ErrorCode;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LottoDrawService {

  private static final String MSG_NOT_FOUND = "회차 %d를 찾을 수 없습니다.";
  private static final String MSG_DUPLICATE = "이미 등록된 회차입니다: %d";
  private static final String MSG_PATH_MISMATCH = "요청 경로의 회차 번호와 본문의 회차 번호가 다릅니다.";
  private static final String MSG_CSV_DUPLICATE = "CSV에 같은 회차가 여러 번 있습니다: %d";

  private final LottoDrawMapper drawMapper;
  private final ApplicationEventPublisher eventPublisher;

  public LottoDrawService(LottoDrawMapper drawMapper, ApplicationEventPublisher eventPublisher) {
    this.drawMapper = drawMapper;
    this.eventPublisher = eventPublisher;
  }

  public List<LottoDraw> findAll() {
    return drawMapper.findAllDesc().stream().map(LottoDrawConverter::toDomain).toList();
  }

  public LottoDraw findOne(int drawNo) {
    return LottoDrawConverter.toDomain(requireRow(drawNo));
  }

  @Transactional
  public LottoDraw register(DrawRequest request) {
    LottoDraw draw = request.toDomain();
    ensureNotRegistered(draw.drawNo());
    save(draw);
    return draw;
  }

  @Transactional
  public LottoDraw update(int drawNo, DrawRequest request) {
    LottoDraw draw = request.toDomain();
    requireRow(drawNo);
    if (draw.drawNo() != drawNo) {
      throw new BusinessException(ErrorCode.INVALID_INPUT, MSG_PATH_MISMATCH);
    }
    drawMapper.update(LottoDrawConverter.toRow(draw));
    eventPublisher.publishEvent(new DrawChangedEvent(drawNo));
    return draw;
  }

  @Transactional
  public void delete(int drawNo) {
    requireRow(drawNo);
    drawMapper.deleteByDrawNo(drawNo);
    eventPublisher.publishEvent(new DrawChangedEvent(drawNo));
  }

  /**
   * CSV 전체를 한 번에 가져온다. 한 행이라도 실패하면 전부 취소한다(부분 저장 방지).
   */
  @Transactional
  public int importCsv(String csvContent) {
    List<LottoDraw> draws = CsvDrawParser.parse(csvContent).stream()
        .map(DrawRequest::toDomain)
        .toList();
    validateImportable(draws);
    draws.forEach(this::save);
    return draws.size();
  }

  private void validateImportable(List<LottoDraw> draws) {
    for (LottoDraw draw : draws) {
      ensureNotRegistered(draw.drawNo());
    }
    long distinctCount = draws.stream().map(LottoDraw::drawNo).distinct().count();
    if (distinctCount != draws.size()) {
      throw new BusinessException(ErrorCode.INVALID_INPUT, String.format(MSG_CSV_DUPLICATE, firstDuplicate(draws)));
    }
  }

  private int firstDuplicate(List<LottoDraw> draws) {
    return draws.stream()
        .map(LottoDraw::drawNo)
        .filter(drawNo -> draws.stream().filter(d -> d.drawNo() == drawNo).count() > 1)
        .findFirst()
        .orElseThrow();
  }

  private void save(LottoDraw draw) {
    drawMapper.insert(LottoDrawConverter.toRow(draw));
    eventPublisher.publishEvent(new DrawChangedEvent(draw.drawNo()));
  }

  private void ensureNotRegistered(int drawNo) {
    if (drawMapper.findByDrawNo(drawNo) != null) {
      throw new BusinessException(ErrorCode.DUPLICATE_RESOURCE, String.format(MSG_DUPLICATE, drawNo));
    }
  }

  private LottoDrawRow requireRow(int drawNo) {
    LottoDrawRow row = drawMapper.findByDrawNo(drawNo);
    if (row == null) {
      throw new BusinessException(ErrorCode.NOT_FOUND, String.format(MSG_NOT_FOUND, drawNo));
    }
    return row;
  }
}
