package com.example.cpsa

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.security.Principal

@SpringBootTest
class ExamServiceTest(@Autowired val service: ExamService) {
    private val user = Principal { "alice" }
    @Test fun `prevents too many answers for P question`() {
        service.startQuestion(2)
        org.junit.jupiter.api.assertThrows<IllegalArgumentException> { service.submit(user, AnswerRequest(mapOf("a" to "true", "b" to "true", "c" to "true", "d" to "true"))) }
    }
    @Test fun `counts submitted answers in distribution`() {
        service.startQuestion(1)
        service.submit(user, AnswerRequest(mapOf("c" to "true")))
        val distribution = service.revealCorrect()
        assertThat(distribution.buckets.first { it.key == "c" }.count).isEqualTo(1)
        assertThat(distribution.buckets.first { it.key == "c" }.correct).isTrue()
    }

    @Test fun `reset clears active question and submitted answers`() {
        service.startQuestion(1)
        service.submit(user, AnswerRequest(mapOf("c" to "true")))

        val reset = service.reset()

        assertThat(reset.currentQuestionNumber).isNull()
        assertThat(reset.phase).isEqualTo("IDLE")
        assertThat(reset.submitted).isEqualTo(0)
        assertThat(service.publicState().currentQuestion).isNull()
    }
}
