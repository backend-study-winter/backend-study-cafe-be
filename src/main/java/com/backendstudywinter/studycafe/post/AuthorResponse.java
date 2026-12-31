package com.backendstudywinter.studycafe.post;

import com.backendstudywinter.studycafe.member.Member;

public record AuthorResponse(Integer memberId, String nickname, boolean withdrawn) {

    public static AuthorResponse from(Member member){
        boolean withdrawn = member.getWithdrawnAt() != null;
        String nickname = withdrawn? "탈퇴한 회원" : member.getNickname();
        return new AuthorResponse(member.getId(),nickname,withdrawn);
    }

}
