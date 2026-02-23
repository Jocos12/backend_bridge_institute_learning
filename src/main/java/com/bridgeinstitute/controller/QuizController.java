package com.bridgeinstitute.controller;

import com.bridgeinstitute.dto.common.ApiResponse;
import com.bridgeinstitute.dto.quiz.*;
import com.bridgeinstitute.service.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @GetMapping("/quizzes/{quizId}")
    public ResponseEntity<ApiResponse<QuizResponse>> getQuiz(@PathVariable Long quizId, @RequestParam(defaultValue = "false") boolean includeAnswers) {
        return ResponseEntity.ok(ApiResponse.success(quizService.getQuiz(quizId, includeAnswers)));
    }

    @PostMapping("/instructor/modules/{moduleId}/quizzes")
    public ResponseEntity<ApiResponse<QuizResponse>> createQuiz(@PathVariable Long moduleId, @Valid @RequestBody QuizRequest request) {
        return ResponseEntity.ok(ApiResponse.success(quizService.createQuiz(moduleId, request)));
    }

    @PostMapping("/instructor/courses/{courseId}/final-exam")
    public ResponseEntity<ApiResponse<QuizResponse>> createFinalExam(@PathVariable Long courseId, @Valid @RequestBody QuizRequest request) {
        return ResponseEntity.ok(ApiResponse.success(quizService.createFinalExam(courseId, request)));
    }

    @PostMapping("/quizzes/{quizId}/submit")
    public ResponseEntity<ApiResponse<QuizAttemptResponse>> submitQuiz(@PathVariable Long quizId, @Valid @RequestBody SubmitQuizRequest request) {
        return ResponseEntity.ok(ApiResponse.success(quizService.submitQuiz(quizId, request)));
    }

    @GetMapping("/users/{userId}/quiz-attempts")
    public ResponseEntity<ApiResponse<List<QuizAttemptResponse>>> getMyAttempts(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(quizService.getMyAttempts(userId)));
    }
}
