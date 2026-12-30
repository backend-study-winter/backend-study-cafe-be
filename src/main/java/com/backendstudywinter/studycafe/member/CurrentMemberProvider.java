package com.backendstudywinter.studycafe.member;

import org.springframework.stereotype.Component;

@Component
public class CurrentMemberProvider {

    private static final String TEST_MEMBER_EMAIL = "week1-author@example.test";

    private final MemberRepository memberRepository;

    public CurrentMemberProvider(MemberRepository memberRepository){
        this.memberRepository = memberRepository;
    }

    public Member getCurrentMember(){
        return memberRepository.findByEmail(TEST_MEMBER_EMAIL)
                .orElseThrow(()-> new IllegalStateException("테스트 회원이 없습니다."));
    }
}

