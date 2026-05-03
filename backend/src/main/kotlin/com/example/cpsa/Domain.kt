package com.example.cpsa

import jakarta.validation.constraints.NotBlank

enum class QuestionType { A, P, K }
data class AnswerOption(val id: String = "", val text: String = "")
data class Question(
    val number: Int = 0,
    val id: String = "",
    val type: QuestionType = QuestionType.A,
    val points: Double = 0.0,
    val pick: Int? = null,
    val text: String = "",
    val labels: List<String> = emptyList(),
    val options: List<AnswerOption> = emptyList(),
    val correct: Any? = null
)
data class QuestionsFile(val questions: List<Question> = emptyList())

data class PublicQuestionDto(val number: Int, val id: String, val type: QuestionType, val points: Double, val pick: Int?, val text: String, val labels: List<String>, val options: List<AnswerOption>, val revealedCorrect: Any? = null)
data class AnswerRequest(val selections: Map<String, String> = emptyMap())
data class LoginRequest(@field:NotBlank val username: String = "", @field:NotBlank val password: String = "")
data class RegisterRequest(@field:NotBlank val username: String = "", @field:NotBlank val password: String = "")
data class UserDto(val username: String, val roles: List<String>)
data class SessionStateDto(val currentQuestion: PublicQuestionDto?, val phase: String, val answered: Boolean)
data class AdminStateDto(val currentQuestionNumber: Int?, val phase: String, val submitted: Int, val users: Int)
data class DistributionDto(val questionNumber: Int, val type: QuestionType, val labels: List<String>, val buckets: List<BucketDto>)
data class BucketDto(val key: String, val label: String, val count: Int, val correct: Boolean = false)
