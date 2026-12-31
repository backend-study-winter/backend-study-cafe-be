package com.backendstudywinter.studycafe.summary;

import com.backendstudywinter.studycafe.member.MemberRepository;
import com.backendstudywinter.studycafe.post.AssignmentPostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SummaryService {

    private final MemberRepository memberRepository;
    private final AssignmentPostRepository assignmentPostRepository;

    public SummaryService(MemberRepository memberRepository,
                          AssignmentPostRepository assignmentPostRepository){
        this.memberRepository = memberRepository;
        this.assignmentPostRepository = assignmentPostRepository;
    }

    @Transactional(readOnly = true)
    public SummaryResponse getSummary(){
        long activeMemberCount = memberRepository.countByWithdrawnAtIsNull();
        long postCount = assignmentPostRepository.count();
        return new SummaryResponse(activeMemberCount, postCount);
    }

}
