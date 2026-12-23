package com.backendstudywinter.studycafe.member;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;

@Getter
@Entity
@Table(name = "members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_id")
    private Integer id;

    @Column
    private String nickname;

    @Column
    private String email;

    @Column(name = "withdrawn_at")
    private Instant withdrawnAt;

    protected Member(){ }

    //public Integer getId() {return id;}
    //public String ge tNickname() {return nickname;}
    //public String getEmail() {return email;}
    //public Instant getWithdrawnAt(){return withdrawnAt;}

}
