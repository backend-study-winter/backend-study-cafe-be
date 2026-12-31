package com.backendstudywinter.studycafe.summary;

import io.swagger.v3.oas.annotations.media.Schema;

public record SummaryResponse(
        @Schema(description = "탈퇴하지 않은 회원 수", example = "4") long activeMemberCount,
        @Schema(description = "전체 과제 수", example = "13") long postCount
) {
}
