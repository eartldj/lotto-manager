package com.starter.lotto.recommend;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RecommendationMapper {

  int insert(RecommendationRow row);

  List<RecommendationRow> findByTargetDrawNo(int targetDrawNo);

  List<RecommendationRow> findAll();
}
