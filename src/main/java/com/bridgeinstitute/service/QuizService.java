package com.bridgeinstitute.service;

import com.bridgeinstitute.dto.quiz.*;
import com.bridgeinstitute.entity.Answer;
import com.bridgeinstitute.entity.Course;
import com.bridgeinstitute.entity.Enrollment;
import com.bridgeinstitute.entity.Question;
import com.bridgeinstitute.entity.QuestionOption;
import com.bridgeinstitute.entity.Quiz;
import com.bridgeinstitute.entity.QuizAttempt;
import com.bridgeinstitute.entity.Role;
import com.bridgeinstitute.entity.User;
import com.bridgeinstitute.exception.BadRequestException;
import com.bridgeinstitute.exception.ResourceNotFoundException;
import com.bridgeinstitute.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;
    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository optionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final AnswerRepository answerRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CertificateService certificateService;
    private final EmailService emailService;

    @Value("${certificate.passing-grade:70}")
    private int certificatePassingGrade;

    @Transactional(readOnly = true)
    public QuizResponse getQuiz(Long quizId, boolean includeCorrectAnswers) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", quizId));
        return toQuizResponse(quiz, includeCorrectAnswers);
    }

    @Transactional
    public QuizResponse createQuiz(Long moduleId, QuizRequest request) {
        com.bridgeinstitute.entity.Module module = getModuleFromModuleId(moduleId);
        Quiz quiz = Quiz.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .passingScore(request.getPassingScore() != null ? request.getPassingScore() : 50)
                .timeLimitMinutes(request.getTimeLimitMinutes() != null ? request.getTimeLimitMinutes() : 30)
                .isFinalExam(request.getIsFinalExam() != null ? request.getIsFinalExam() : false)
                .module(module)
                .course(module.getCourse())
                .build();
        quiz = quizRepository.save(quiz);

        if (request.getQuestions() != null) {
            for (int i = 0; i < request.getQuestions().size(); i++) {
                QuestionRequest qReq = request.getQuestions().get(i);
                addQuestionToQuiz(quiz, qReq, i);
            }
        }

        return toQuizResponse(quiz, true);
    }

    @Transactional
    public QuizResponse createFinalExam(Long courseId, QuizRequest request) {
        Course course = getCourseFromCourseId(courseId);
        if (quizRepository.findByCourseIdAndIsFinalExamTrue(courseId).isPresent()) {
            throw new BadRequestException("Final exam already exists for this course");
        }
        Quiz quiz = Quiz.builder()
                .title(request.getTitle() != null ? request.getTitle() : "Final Exam")
                .description(request.getDescription())
                .passingScore(request.getPassingScore() != null ? request.getPassingScore() : certificatePassingGrade)
                .timeLimitMinutes(request.getTimeLimitMinutes() != null ? request.getTimeLimitMinutes() : 60)
                .isFinalExam(true)
                .module(null)
                .course(course)
                .build();
        quiz = quizRepository.save(quiz);

        if (request.getQuestions() != null) {
            for (int i = 0; i < request.getQuestions().size(); i++) {
                addQuestionToQuiz(quiz, request.getQuestions().get(i), i);
            }
        }
        return toQuizResponse(quiz, true);
    }

    @Transactional
    public QuizAttemptResponse submitQuiz(Long quizId, SubmitQuizRequest request) {
        User user = getCurrentUser();
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", quizId));

        Enrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(user.getId(), quiz.getCourse().getId())
                .orElseThrow(() -> new BadRequestException("Must be enrolled to take quiz"));

        double totalPoints = 0;
        double earnedPoints = 0;
        List<Answer> answers = new ArrayList<>();
        Map<Long, Question> questionMap = quiz.getQuestions().stream().collect(Collectors.toMap(Question::getId, q -> q));

        for (AnswerSubmitRequest ansReq : request.getAnswers()) {
            Question question = questionMap.get(ansReq.getQuestionId());
            if (question == null) continue;

            totalPoints += question.getPoints();
            double points = 0;
            boolean correct = false;

            if (question.getType() == Question.QuestionType.MULTIPLE_CHOICE && ansReq.getSelectedOptionId() != null) {
                QuestionOption selected = question.getOptions().stream()
                        .filter(o -> o.getId().equals(ansReq.getSelectedOptionId()))
                        .findFirst().orElse(null);
                if (selected != null && selected.getIsCorrect()) {
                    points = question.getPoints();
                    correct = true;
                }
            } else if (question.getType() == Question.QuestionType.TRUE_FALSE && ansReq.getTextAnswer() != null) {
                String normalized = ansReq.getTextAnswer().trim().toLowerCase();
                String correctVal = question.getCorrectAnswer() != null ? question.getCorrectAnswer().trim().toLowerCase() : "";
                if (normalized.equals(correctVal) || normalized.equals("true") && correctVal.equals("true")
                        || normalized.equals("false") && correctVal.equals("false")) {
                    points = question.getPoints();
                    correct = true;
                }
            } else if (question.getType() == Question.QuestionType.SHORT_ANSWER && question.getCorrectAnswer() != null
                    && ansReq.getTextAnswer() != null) {
                if (ansReq.getTextAnswer().trim().equalsIgnoreCase(question.getCorrectAnswer().trim())) {
                    points = question.getPoints();
                    correct = true;
                }
            }

            earnedPoints += points;
            Answer answer = Answer.builder()
                    .question(question)
                    .selectedOption(question.getType() == Question.QuestionType.MULTIPLE_CHOICE && ansReq.getSelectedOptionId() != null
                            ? question.getOptions().stream().filter(o -> o.getId().equals(ansReq.getSelectedOptionId())).findFirst().orElse(null)
                            : null)
                    .textAnswer(ansReq.getTextAnswer())
                    .correct(correct)
                    .pointsEarned(points)
                    .build();
            answers.add(answer);
        }

        double score = totalPoints > 0 ? (100.0 * earnedPoints / totalPoints) : 0;
        boolean passed = score >= quiz.getPassingScore();

        QuizAttempt attempt = QuizAttempt.builder()
                .user(user)
                .quiz(quiz)
                .score(score)
                .passed(passed)
                .timeSpentSeconds(request.getTimeSpentSeconds() != null ? request.getTimeSpentSeconds() : 0)
                .build();
        attempt = attemptRepository.save(attempt);
        for (Answer a : answers) {
            a.setAttempt(attempt);
            answerRepository.save(a);
        }

        emailService.sendQuizResultNotification(user, quiz.getTitle(), score, passed,
                user.getPreferredLanguage() != null ? user.getPreferredLanguage() : "en");

        if (quiz.getIsFinalExam() && passed && score >= certificatePassingGrade) {
            enrollment.setCompleted(true);
            enrollment.setCompletedAt(java.time.LocalDateTime.now());
            enrollmentRepository.save(enrollment);
            certificateService.autoGenerateIfEligible(user.getId(), quiz.getCourse().getId());
        }

        return toQuizAttemptResponse(attempt);
    }

    @Transactional(readOnly = true)
    public List<QuizAttemptResponse> getMyAttempts(Long userId) {
        User current = getCurrentUser();
        if (!current.getId().equals(userId) && current.getRole() != Role.ADMIN && current.getRole() != Role.INSTRUCTOR) {
            throw new BadRequestException("Unauthorized");
        }
        return attemptRepository.findByUserId(userId).stream()
                .map(this::toQuizAttemptResponse)
                .collect(Collectors.toList());
    }

    private void addQuestionToQuiz(Quiz quiz, QuestionRequest qReq, int idx) {
        Question question = Question.builder()
                .text(qReq.getText())
                .type(qReq.getType())
                .orderIndex(qReq.getOrderIndex() != null ? qReq.getOrderIndex() : idx)
                .points(qReq.getPoints() != null ? qReq.getPoints() : 1.0)
                .correctAnswer(qReq.getCorrectAnswer())
                .quiz(quiz)
                .build();
        question = questionRepository.save(question);
        if (qReq.getOptions() != null) {
            for (int j = 0; j < qReq.getOptions().size(); j++) {
                QuestionOptionRequest oReq = qReq.getOptions().get(j);
                QuestionOption opt = QuestionOption.builder()
                        .text(oReq.getText())
                        .isCorrect(oReq.getIsCorrect() != null ? oReq.getIsCorrect() : false)
                        .orderIndex(oReq.getOrderIndex() != null ? oReq.getOrderIndex() : j)
                        .question(question)
                        .build();
                optionRepository.save(opt);
            }
        }
    }

    private QuizResponse toQuizResponse(Quiz quiz, boolean includeCorrectAnswers) {
        List<QuestionResponse> questions = quiz.getQuestions().stream()
                .map(q -> toQuestionResponse(q, includeCorrectAnswers))
                .collect(Collectors.toList());
        return QuizResponse.builder()
                .id(quiz.getId())
                .title(quiz.getTitle())
                .description(quiz.getDescription())
                .passingScore(quiz.getPassingScore())
                .timeLimitMinutes(quiz.getTimeLimitMinutes())
                .isFinalExam(quiz.getIsFinalExam())
                .moduleId(quiz.getModule() != null ? quiz.getModule().getId() : null)
                .courseId(quiz.getCourse() != null ? quiz.getCourse().getId() : null)
                .questions(questions)
                .build();
    }

    private QuestionResponse toQuestionResponse(Question q, boolean includeCorrectAnswers) {
        List<QuestionOptionResponse> options = q.getOptions().stream()
                .map(o -> QuestionOptionResponse.builder()
                        .id(o.getId())
                        .text(o.getText())
                        .isCorrect(includeCorrectAnswers ? o.getIsCorrect() : null)
                        .orderIndex(o.getOrderIndex())
                        .build())
                .collect(Collectors.toList());
        return QuestionResponse.builder()
                .id(q.getId())
                .text(q.getText())
                .type(q.getType())
                .orderIndex(q.getOrderIndex())
                .points(q.getPoints())
                .options(options)
                .build();
    }

    private QuizAttemptResponse toQuizAttemptResponse(QuizAttempt a) {
        List<AnswerResponse> answerResponses = a.getAnswers().stream()
                .map(ans -> AnswerResponse.builder()
                        .id(ans.getId())
                        .questionId(ans.getQuestion().getId())
                        .questionText(ans.getQuestion().getText())
                        .correct(ans.getCorrect())
                        .pointsEarned(ans.getPointsEarned())
                        .build())
                .collect(Collectors.toList());
        return QuizAttemptResponse.builder()
                .id(a.getId())
                .quizId(a.getQuiz().getId())
                .quizTitle(a.getQuiz().getTitle())
                .score(a.getScore())
                .passed(a.getPassed())
                .timeSpentSeconds(a.getTimeSpentSeconds())
                .answers(answerResponses)
                .submittedAt(a.getSubmittedAt())
                .build();
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new BadRequestException("User not found"));
    }

    private com.bridgeinstitute.entity.Module getModuleFromModuleId(Long moduleId) {
        return moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", moduleId));
    }

    private Course getCourseFromCourseId(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course", courseId));
    }
}
