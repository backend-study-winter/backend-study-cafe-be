package com.backendstudywinter.studycafe.post;

public class PostNotFoundException extends RuntimeException {

    public PostNotFoundException() {
        super("과제를 찾을 수 없습니다.");
    }
}
