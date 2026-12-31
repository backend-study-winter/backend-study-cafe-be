package com.backendstudywinter.studycafe.post;

import com.backendstudywinter.studycafe.member.Member;
import jakarta.persistence.Entity;
import jakarta.persistence.*;
import lombok.Getter;


import java.time.Instant;

@Getter
@Entity
@Table(name = "assignment_posts" )
public class AssignmentPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "post_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id")
    private Member author;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String title;

    @Column(nullable = false, columnDefinition = "MEDIUMTEXT")
    private String content;

    @Column(name = "created_at",nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at"  )
    private Instant updatedAt;

    protected AssignmentPost(){ }

    public AssignmentPost(Member author, String title, String content){
        this.author = author;
        this.title = title;
        this.content = content;
        this.createdAt = Instant.now();
    }
}
