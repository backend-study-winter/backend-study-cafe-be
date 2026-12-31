package com.backendstudywinter.studycafe.post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AssignmentPostRepository extends JpaRepository<AssignmentPost, Integer>{
    @Override
    @EntityGraph(attributePaths = "author")
    Page<AssignmentPost> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "author")
    Optional<AssignmentPost> findById(Integer id);
}
