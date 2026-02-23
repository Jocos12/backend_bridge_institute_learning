package com.bridgeinstitute.repository;

import com.bridgeinstitute.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    List<QuizAttempt> findByUserId(Long userId);

    List<QuizAttempt> findByUserIdAndQuizId(Long userId, Long quizId);

    @Query("SELECT qa FROM QuizAttempt qa WHERE qa.user.id = :userId AND qa.quiz.course.id = :courseId AND qa.quiz.isFinalExam = true ORDER BY qa.submittedAt DESC")
    Optional<QuizAttempt> findLatestFinalExamAttempt(@Param("userId") Long userId, @Param("courseId") Long courseId);

    @Query("SELECT qa FROM QuizAttempt qa WHERE qa.quiz.course.id = :courseId ORDER BY qa.score DESC")
    List<QuizAttempt> findTopScorersByCourse(@Param("courseId") Long courseId);
}
