package com.example.cpsa

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.fasterxml.jackson.module.kotlin.readValue
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Repository

@Repository
class QuestionRepository {
    private val mapper = ObjectMapper(YAMLFactory()).registerModule(KotlinModule.Builder().build())
    private val questions: List<Question> = ClassPathResource("questions.yml").inputStream.use { mapper.readValue<QuestionsFile>(it).questions }
    fun all(): List<Question> = questions.sortedBy { it.number }
    fun find(number: Int): Question = all().firstOrNull { it.number == number } ?: throw NoSuchElementException("Question $number not found")
    fun toPublic(question: Question, reveal: Boolean): PublicQuestionDto = PublicQuestionDto(question.number, question.id, question.type, question.points, question.pick, question.text, question.labels, question.options, if (reveal) question.correct else null)
}
