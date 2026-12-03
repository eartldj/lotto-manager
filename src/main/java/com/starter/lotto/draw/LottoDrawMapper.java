package com.starter.lotto.draw;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LottoDrawMapper {

  int insert(LottoDrawRow row);

  int update(LottoDrawRow row);

  int deleteByDrawNo(int drawNo);

  LottoDrawRow findByDrawNo(int drawNo);

  List<LottoDrawRow> findAllDesc();
}
