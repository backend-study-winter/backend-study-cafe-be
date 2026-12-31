package com.backendstudywinter.studycafe.post;

import com.backendstudywinter.studycafe.common.ErrorResponse;
import com.backendstudywinter.studycafe.common.InvalidInputException;
import com.backendstudywinter.studycafe.common.PageResponse;
import com.backendstudywinter.studycafe.member.CurrentMemberProvider;
import com.backendstudywinter.studycafe.member.Member;
import com.backendstudywinter.studycafe.member.MemberRepository;
import org.springframework.data.domain.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;

@Service
public class PostService {

    private static final int TITLE_STORAGE_BYTES = 65_535;
    private static final int CONTENT_STORAGE_BYTES = 16_777_215;

    private static final String TEST_MEMBER_EMAIL = "week1-author@example.test";

    private final CurrentMemberProvider currentMemberProvider;
    private final AssignmentPostRepository postRepository;

    public PostService(CurrentMemberProvider currentMemberProvider,
                       AssignmentPostRepository postRepository){
        this.currentMemberProvider = currentMemberProvider;
        this.postRepository = postRepository;
    }

    @Transactional
    public PostCreateResponse create(PostCreateRequest request){
        String title = request.title()== null ? "" : request.title().strip();
        String content =  request.content() == null? "" : request.content().strip();

        List<ErrorResponse.FieldReason> errors = new ArrayList<>();

        if(isInvalidLength(title,2,100)){
            errors.add(new ErrorResponse.FieldReason("title",
                    "제목은 앞뒤 공백을 제외하고 2~100자로 입력해주세요."));
        } else if (title.getBytes(StandardCharsets.UTF_8).length > TITLE_STORAGE_BYTES) {
            errors.add(new ErrorResponse.FieldReason("title", "제목이 저장 가능한 크기를 초과했습니다."));
        }
        if(isInvalidLength(content,1,10000)){
            errors.add(new ErrorResponse.FieldReason("content",
                    "내용은 1~10,000자로 입력해주세요."));
        } else if (content.getBytes(StandardCharsets.UTF_8).length > CONTENT_STORAGE_BYTES) {
            errors.add(new ErrorResponse.FieldReason("content", "내용이 저장 가능한 크기를 초과했습니다."));
        }

        if(!errors.isEmpty()){
            throw new InvalidInputException(errors);
        }

        Member author = currentMemberProvider.getCurrentMember();

        AssignmentPost post = new AssignmentPost(author,title,content);

        AssignmentPost saved = postRepository.save(post);

        return new PostCreateResponse(saved.getId());
    }

    @Transactional(readOnly = true)
    public PostDetailResponse getDetail(Integer postId){
        AssignmentPost post = postRepository.findById(postId)
                .orElseThrow(()-> new PostNotFoundException());

        Member currentMember = currentMemberProvider.getCurrentMember();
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

        if((long) page *size > Integer.MAX_VALUE){
            Page<PostSummaryResponse> empty=
                    new PageImpl<>(List.of(), pageable,postRepository.count());
            return PageResponse.from(empty);
        }

        Page<PostSummaryResponse> result = postRepository.findAll(pageable)
                .map(post -> PostSummaryResponse.from(post));
        return PageResponse.from(result);
    }



    private boolean isInvalidLength(String text, int min, int max){
        int length = countCharacters(text);
        return length < min || length > max;
    }

    private int countCharacters(String text){
        BreakIterator iterator = BreakIterator.getCharacterInstance();
        iterator.setText(text);
        int count = 0;
        while (iterator.next() != BreakIterator.DONE){
            count++;
        }
        return count;
    }

}
