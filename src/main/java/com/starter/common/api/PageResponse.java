package com.starter.common.api;

import java.util.List;

/**
 * 페이징 조회 결과. 목록 화면과 API가 같은 구조를 쓰도록 공통화한다.
 */
public record PageResponse<T>(
    List<T> content,
    int page,
    int size,
    long totalElements,
    int totalPages) {

  public PageResponse {
    if (size <= 0) {
      throw new IllegalArgumentException("페이지 크기는 1 이상이어야 합니다: " + size);
    }
    content = List.copyOf(content);
  }

  public static <T> PageResponse<T> of(List<T> content, int page, int size, long totalElements) {
    // 잘못된 크기는 생성자에서 거부하므로, 여기서는 0으로 나누지 않도록 먼저 가드한다.
    int totalPages = size <= 0 ? 0 : (int) ((totalElements + size - 1) / size);
    return new PageResponse<>(content, page, size, totalElements, totalPages);
  }
}
