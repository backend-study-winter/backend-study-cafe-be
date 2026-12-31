package com.backendstudywinter.studycafe.post;

import com.backendstudywinter.studycafe.common.ErrorResponse;
import com.backendstudywinter.studycafe.common.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/posts")
@Tag(name = "과제", description = "과제 제출, 상세 조회, 목록 조회")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @Operation(summary = "과제 제출", description = "제목과 본문의 앞뒤 공백을 제거한 뒤 과제를 저장합니다.")
    @ApiResponse(responseCode = "201", description = "과제 생성 완료", useReturnTypeSchema = true,
            headers = @Header(name = "Location", description = "생성된 과제의 상세 조회 경로",
                    schema = @Schema(type = "string", format = "uri-reference", example = "/api/posts/114")))
    @ApiResponse(responseCode = "400", description = "INVALID_INPUT · 요청 본문 형식 또는 입력값 오류",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    public ResponseEntity<PostCreateResponse> create(@RequestBody PostCreateRequest request) {
        PostCreateResponse response = postService.create(request);
        URI location = URI.create("/api/posts/" + response.postId());
        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "과제 상세 조회")
    @ApiResponse(responseCode = "200", description = "과제 상세 조회 성공", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "INVALID_INPUT · 과제 ID가 정수가 아님",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "POST_NOT_FOUND · 해당 과제가 없음",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{postId}")
    public ResponseEntity<PostDetailResponse> getDetail(
            @Parameter(description = "과제 ID", example = "114") @PathVariable Integer postId) {
        PostDetailResponse response = postService.getDetail(postId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "과제 목록 조회",
            description = "작성일 최신순으로 조회합니다. 작성일이 같으면 과제 ID가 큰 순으로 정렬합니다. "
                    + "요청한 페이지에 과제가 없으면 items는 빈 배열입니다.")
    @ApiResponse(responseCode = "200", description = "과제 목록과 페이지 정보", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "INVALID_INPUT · 페이지 번호 또는 페이지 크기 오류",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public ResponseEntity<PageResponse<PostSummaryResponse>> getList(
            @Parameter(description = "0부터 시작하는 페이지 번호",
                    schema = @Schema(type = "integer", format = "int32", minimum = "0", defaultValue = "0"))
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "페이지당 과제 수",
                    schema = @Schema(type = "integer", format = "int32", minimum = "1", maximum = "50", defaultValue = "10"))
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(postService.getList(page,size));
    }


}
