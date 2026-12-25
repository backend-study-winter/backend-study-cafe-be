package com.backendstudywinter.studycafe.post;

import com.backendstudywinter.studycafe.member.Member;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignmentPostRepository extends JpaRepository<AssignmentPost, Integer>{
@Override
@EntityGraph(attributePaths = "author")
Page<AssignmentPost> findAll(Pageable pageable);
}
