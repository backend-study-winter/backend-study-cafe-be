
package com.backendstudywinter.studycafe.post;

import org.springframework.http.HttpStatus;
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

    // F-11 과제 제출
    @PostMapping
    public ResponseEntity<CreateResponse> createPost(
            @RequestBody CreateRequest request
    ) {
        int postId = postService.create(request.title(), request.content());

        return ResponseEntity
                .created(URI.create("/api/posts/" + postId))
                .body(new CreateResponse(postId));
    }

    // F-07 과제 목록 조회
    @GetMapping
    public ResponseEntity<PostService.PostPage> getPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(
                postService.getPosts(page, size)
        );
    }

    // F-10 과제 상세 조회
    @GetMapping("/{postId}")
    public ResponseEntity<PostService.PostDetail> getPost(
            @PathVariable int postId
    ) {
        return ResponseEntity.ok(
                postService.getPost(postId)
        );
    }

    public record CreateRequest(String title, String content) {}

    public record CreateResponse(int postId) {}

}

