package com.starter.lotto.draw;

import com.starter.common.api.ApiResponse;
import com.starter.common.exception.BusinessException;
import com.starter.common.exception.ErrorCode;
import jakarta.validation.Valid;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/draws")
public class LottoDrawController {

  private static final long MAX_CSV_BYTES = 1024L * 1024L;
  private static final String MSG_EMPTY_FILE = "업로드한 파일이 비어 있습니다.";
  private static final String MSG_FILE_TOO_LARGE = "CSV 파일은 1MB 이하여야 합니다.";
  private static final String MSG_READ_FAILED = "파일을 읽을 수 없습니다.";

  private final LottoDrawService drawService;

  public LottoDrawController(LottoDrawService drawService) {
    this.drawService = drawService;
  }

  @GetMapping
  public ApiResponse<List<DrawResponse>> list() {
    List<DrawResponse> draws = drawService.findAll().stream().map(DrawResponse::from).toList();
    return ApiResponse.ok(draws);
  }

  @GetMapping("/{drawNo}")
  public ApiResponse<DrawResponse> get(@PathVariable int drawNo) {
    return ApiResponse.ok(DrawResponse.from(drawService.findOne(drawNo)));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<DrawResponse>> register(@Valid @RequestBody DrawRequest request) {
    DrawResponse created = DrawResponse.from(drawService.register(request));
    return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
  }

  @PutMapping("/{drawNo}")
  public ApiResponse<DrawResponse> update(@PathVariable int drawNo, @Valid @RequestBody DrawRequest request) {
    return ApiResponse.ok(DrawResponse.from(drawService.update(drawNo, request)));
  }

  @DeleteMapping("/{drawNo}")
  public ApiResponse<Void> delete(@PathVariable int drawNo) {
    drawService.delete(drawNo);
    return ApiResponse.ok(null);
  }

  @PostMapping("/import")
  public ApiResponse<Integer> importCsv(@RequestParam("file") MultipartFile file) {
    String content = readCsv(file);
    return ApiResponse.ok(drawService.importCsv(content));
  }

  private String readCsv(MultipartFile file) {
    if (file.isEmpty()) {
      throw new BusinessException(ErrorCode.INVALID_INPUT, MSG_EMPTY_FILE);
    }
    if (file.getSize() > MAX_CSV_BYTES) {
      throw new BusinessException(ErrorCode.INVALID_INPUT, MSG_FILE_TOO_LARGE);
    }
    try {
      return new String(file.getBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new BusinessException(ErrorCode.INTERNAL_ERROR, MSG_READ_FAILED, e);
    }
  }
}
