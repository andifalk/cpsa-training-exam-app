package com.example.cpsa

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class QuestionRepositoryTest {
    private val repo = QuestionRepository()
    @Test fun `loads all 38 sample questions`() {
        assertThat(repo.all()).hasSize(38)
        assertThat(repo.find(1).correct).isEqualTo(listOf("c"))
    }
    @Test fun `public question hides correct answers by default`() {
        assertThat(repo.toPublic(repo.find(2), false).revealedCorrect).isNull()
        assertThat(repo.toPublic(repo.find(2), true).revealedCorrect).isEqualTo(listOf("a","b","c"))
    }
}
