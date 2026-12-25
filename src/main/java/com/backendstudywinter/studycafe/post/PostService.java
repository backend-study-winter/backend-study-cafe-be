package com.backendstudywinter.studycafe.post;

import com.backendstudywinter.studycafe.common.ErrorResponse;
import com.backendstudywinter.studycafe.common.InvalidInputException;
import com.backendstudywinter.studycafe.common.PageResponse;
import com.backendstudywinter.studycafe.member.Member;
import com.backendstudywinter.studycafe.member.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PostService {

    private static final String TEST_MEMBER_EMAIL = "week1-author@example.test";

    private final MemberRepository memberRepository;
    private final AssignmentPostRepository postRepository;

    public PostService(MemberRepository memberRepository,
                       AssignmentPostRepository postRepository){
        this.memberRepository = memberRepository;
        this.postRepository = postRepository;
    }

    @Transactional
    public PostCreateResponse create(PostCreateRequest request){
        String title = request.title()== null ? "" : request.title().strip();
        String content =  request.content() == null? "" : request.content().strip();

        List<ErrorResponse.FieldReason> errors = new ArrayList<>();

        int titleLength = title.codePointCount(0,title.length());
        if(titleLength <2 || titleLength >100){
            errors.add(new ErrorResponse.FieldReason("title",
                    "제목은 앞뒤 공백을 제외하고 2~100자 사이로 입력해주세요."));
        }

        int contentLength = content.codePointCount(0,content.length());
        if(contentLength<1 || contentLength >10000){
            errors.add(new ErrorResponse.FieldReason("content","본문은 앞뒤 공백을 제외하고 1~10,000자로 입력해주세요."));
        }
        if(!errors.isEmpty()){
            throw new InvalidInputException(errors);
        }

        Member author = findCurrentMember();

        AssignmentPost post = new AssignmentPost(author,title,content);

        AssignmentPost saved = postRepository.save(post);

        return new PostCreateResponse(saved.getId());
    }

    @Transactional(readOnly = true)
    public PostDetailResponse getDetail(Integer postId){
        AssignmentPost post = postRepository.findById(postId)
                .orElseThrow(()-> new PostNotFoundException());

        Member currentMember = findCurrentMember();
        boolean mine = post.getAuthor().getId().equals(currentMember.getId());

        return PostDetailResponse.from(post,mine);
    }

    @Transactional(readOnly = true)
    public PageResponse<PostSummaryResponse> getList(int page, int size){
        List<ErrorResponse.FieldReason> errors = new ArrayList<>();
        if(page<0){
            errors.add(new ErrorResponse.FieldReason("page","페이지는 0 이상이여야 합니다."));
        }
        if(size<1 || size>50){
            errors.add(new ErrorResponse.FieldReason("size","크기는 1~50 사이여야 합니다."));
        }
        if(!errors.isEmpty()){
            throw new InvalidInputException(errors);
        }

        Sort sort = Sort.by(Sort.Order.desc("createdAt"),Sort.Order.desc("id"));
        Pageable pageable = PageRequest.of(page,size,sort);

        Page<PostSummaryResponse> result = postRepository.findAll(pageable)
                .map(post -> PostSummaryResponse.from(post));
        return PageResponse.from(result);
    }

    private Member findCurrentMember(){
        return memberRepository.findByEmail(TEST_MEMBER_EMAIL)
                .orElseThrow(()-> new IllegalStateException("테스트 회원이 없습니다."));
    }

}
