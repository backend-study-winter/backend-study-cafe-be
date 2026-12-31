package com.backendstudywinter.studycafe.summary;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/summary")
@Tag(name = "사이드바")
public class SummaryController {

    private final SummaryService summaryService;

    public SummaryController(SummaryService summaryService){
        this.summaryService = summaryService;
    }

    @Operation(summary = "사이드바 요약 조회", description = "활동 회원 수와 전체 과제 수를 반환하는 공개 API입니다.")
    @ApiResponse(responseCode = "200", description = "사이드바 요약 조회 성공", useReturnTypeSchema = true)
    @GetMapping
    public ResponseEntity<SummaryResponse> getSummary(){
        return ResponseEntity.ok(summaryService.getSummary());
    }

}
