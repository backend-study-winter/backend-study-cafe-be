package com.backendstudywinter.studycafe.post;

import com.backendstudywinter.studycafe.member.Member;
import jakarta.persistence.Id;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignmentPostRepository extends JpaRepository<AssignmentPost, Integer>{

}
