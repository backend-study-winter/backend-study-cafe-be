package com.backendstudywinter.studycafe.post;

import com.backendstudywinter.studycafe.common.PageResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public ResponseEntity<PostCreateResponse> create(@RequestBody PostCreateRequest request) {
        PostCreateResponse response = postService.create(request);
        URI location = URI.create("/api/posts/" + response.postId());
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostDetailResponse> getDetail (@PathVariable Integer postId){
        PostDetailResponse response = postService.getDetail(postId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<PageResponse<PostSummaryResponse>> getList(
            @RequestParam(defaultValue = "0")int page,
            @RequestParam(defaultValue = "10")int size){
        return ResponseEntity.ok(postService.getList(page,size));
    }


}
