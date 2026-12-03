package com.starter.lotto.result;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ResultMapper {

  int deleteByDrawNo(int drawNo);

  int insert(ResultRow row);

  List<RankCountRow> countByRank(int drawNo);
}
