package com.example.cpsa

import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.security.web.csrf.CsrfToken
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.*
import java.security.Principal

@RestController
@RequestMapping("/api/auth")
class AuthController(private val users: UserStore, private val auth: AuthenticationManager) {
    @PostMapping("/register") fun register(@Valid @RequestBody req: RegisterRequest): UserDto = users.register(req.username.trim(), req.password)
    @PostMapping("/login") fun login(@Valid @RequestBody req: LoginRequest, request: HttpServletRequest): UserDto {
        val authentication: Authentication = auth.authenticate(UsernamePasswordAuthenticationToken(req.username, req.password))
        SecurityContextHolder.getContext().authentication = authentication
        request.session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext())
        return UserDto(authentication.name, authentication.authorities.map { it.authority!!.removePrefix("ROLE_") })
    }
    @GetMapping("/csrf") fun csrf(token: CsrfToken): Map<String, String> = mapOf("token" to token.token)
    @GetMapping("/me") fun me(principal: Principal, authentication: Authentication): UserDto = UserDto(principal.name, authentication.authorities.map { it.authority!!.removePrefix("ROLE_") })
}

@RestController
@RequestMapping("/api/exam")
class ExamController(private val exam: ExamService) {
    @GetMapping("/public-state") fun publicState() = exam.publicState()
    @GetMapping("/state") fun state(principal: Principal) = exam.stateFor(principal)
    @PostMapping("/answer") fun answer(principal: Principal, @RequestBody request: AnswerRequest) = exam.submit(principal, request)
}

@RestController
@RequestMapping("/api/admin")
class AdminController(private val exam: ExamService, private val repo: QuestionRepository) {
    @GetMapping("/questions") fun questions() = repo.all().map { repo.toPublic(it, true) }
    @GetMapping("/state") fun state() = exam.adminState()
    @PostMapping("/reset") fun reset() = exam.reset()
    @PostMapping("/questions/{number}/open") fun open(@PathVariable number: Int) = exam.startQuestion(number)
    @PostMapping("/next") fun next() = exam.nextQuestion()
    @PostMapping("/results") fun results() = exam.revealResults()
    @PostMapping("/reveal") fun reveal() = exam.revealCorrect()
}

@ControllerAdvice
class ErrorAdvice {
    @ExceptionHandler(IllegalArgumentException::class, IllegalStateException::class, NoSuchElementException::class)
    fun badRequest(ex: RuntimeException): ResponseEntity<Map<String, String>> = ResponseEntity.badRequest().body(mapOf("error" to (ex.message ?: "Ungültige Anfrage")))
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun validation(ex: MethodArgumentNotValidException): ResponseEntity<Map<String, String>> =
        ResponseEntity.badRequest().body(mapOf("error" to (ex.bindingResult.fieldError?.defaultMessage ?: "Ungültige Eingaben")))
}
