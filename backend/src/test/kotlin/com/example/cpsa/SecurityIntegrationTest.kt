package com.example.cpsa

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.get
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest(@Autowired val mvc: MockMvc) {
    private val mapper = jacksonObjectMapper()

    @Test fun `anonymous cannot access exam state`() { mvc.get("/api/exam/state").andExpect { status { isForbidden() } } }
    @Test fun `anonymous websocket handshake is not rejected by security`() { mvc.get("/ws").andExpect { status { isBadRequest() } } }
    @Test fun `participant can register and login`() {
        mvc.post("/api/auth/register") { contentType = MediaType.APPLICATION_JSON; content = mapper.writeValueAsString(RegisterRequest("alice", "secret1")); with(csrf()) }.andExpect { status { isOk() } }
        mvc.post("/api/auth/login") { contentType = MediaType.APPLICATION_JSON; content = mapper.writeValueAsString(LoginRequest("alice", "secret1")); with(csrf()) }.andExpect { status { isOk() }; jsonPath("$.roles[0]") { value("USER") } }
    }
    @Test fun `trainer can open question and user cannot`() {
        mvc.post("/api/admin/questions/1/open") {
            with(user("trainer").roles("ADMIN"))
            with(csrf())
        }.andExpect { status { isOk() } }
        mvc.post("/api/admin/questions/1/open") {
            with(user("bob").roles("USER"))
            with(csrf())
        }.andExpect { status { isForbidden() } }
    }
}
