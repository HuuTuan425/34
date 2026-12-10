package com.haiduong.repository;

import com.haiduong.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    List<Feedback> findAllByOrderByHandledAscCreatedAtDesc();

    long countByHandledFalse();
}
