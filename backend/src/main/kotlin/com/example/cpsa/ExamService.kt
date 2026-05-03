package com.example.cpsa

import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Service
import java.security.Principal
import java.util.concurrent.ConcurrentHashMap

@Service
class ExamService(private val repo: QuestionRepository, private val users: UserStore, private val broker: SimpMessagingTemplate) {
    @Volatile private var currentQuestionNumber: Int? = null
    @Volatile private var phase: String = "IDLE" // IDLE, ANSWERING, RESULTS, REVEALED, FINISHED
    private val answers = ConcurrentHashMap<Int, ConcurrentHashMap<String, Map<String, String>>>()

    fun reset(): AdminStateDto {
        currentQuestionNumber = null
        phase = "IDLE"
        answers.clear()
        publish()
        return adminState()
    }
    fun startQuestion(number: Int): AdminStateDto {
        repo.find(number)
        currentQuestionNumber = number
        phase = "ANSWERING"
        answers.putIfAbsent(number, ConcurrentHashMap())
        publish()
        return adminState()
    }
    fun nextQuestion(): AdminStateDto {
        val next = (currentQuestionNumber ?: 0) + 1
        if (next > repo.all().size) { phase = "FINISHED"; currentQuestionNumber = null; publish(); return adminState() }
        return startQuestion(next)
    }
    fun revealResults(): DistributionDto { phase = "RESULTS"; publish(); return distribution(false) }
    fun revealCorrect(): DistributionDto { phase = "REVEALED"; publish(); return distribution(true) }
    fun stateFor(principal: Principal): SessionStateDto {
        val num = currentQuestionNumber ?: return SessionStateDto(null, phase, false)
        val q = repo.find(num)
        return SessionStateDto(repo.toPublic(q, phase == "REVEALED"), phase, answers[num]?.containsKey(principal.name) == true)
    }
    fun publicState(): SessionStateDto {
        val num = currentQuestionNumber ?: return SessionStateDto(null, phase, false)
        val q = repo.find(num)
        return SessionStateDto(repo.toPublic(q, phase == "REVEALED"), phase, false)
    }
    fun adminState(): AdminStateDto {
        val num = currentQuestionNumber
        return AdminStateDto(num, phase, if (num == null) 0 else answers[num]?.size ?: 0, users.userCount())
    }
    fun submit(principal: Principal, request: AnswerRequest): SessionStateDto {
        check(phase == "ANSWERING") { "Antworten sind aktuell nicht möglich." }
        val q = repo.find(currentQuestionNumber ?: error("Keine aktive Frage"))
        validate(q, request.selections)
        answers.computeIfAbsent(q.number) { ConcurrentHashMap() }[principal.name] = request.selections
        publish()
        return stateFor(principal)
    }
    private fun validate(q: Question, selections: Map<String, String>) {
        val validOptionIds = q.options.map { it.id }.toSet()
        when (q.type) {
            QuestionType.A -> { require(selections.size == 1) { "A-Fragen erlauben genau eine Antwort." }; require(selections.keys.all { it in validOptionIds }) }
            QuestionType.P -> { require(selections.size <= (q.pick ?: 1)) { "Bei dieser P-Frage dürfen maximal ${q.pick} Antworten ausgewählt werden." }; require(selections.keys.all { it in validOptionIds }) }
            QuestionType.K -> { require(selections.keys.all { it in validOptionIds }) ; require(selections.values.all { it in q.labels }) { "Ungültige K-Frage-Auswahl." } }
        }
    }
    fun distribution(includeCorrect: Boolean): DistributionDto {
        val num = currentQuestionNumber ?: error("Keine aktive Frage")
        val q = repo.find(num)
        val submitted = answers[num]?.values ?: emptyList()
        val buckets = when (q.type) {
            QuestionType.A, QuestionType.P -> q.options.map { opt -> BucketDto(opt.id, "${opt.id}) ${opt.text}", submitted.count { it.containsKey(opt.id) }, includeCorrect && correctIds(q).contains(opt.id)) }
            QuestionType.K -> q.options.flatMap { opt -> q.labels.map { label -> val key = "${opt.id}:$label"; BucketDto(key, "${opt.id}) $label", submitted.count { it[opt.id] == label }, includeCorrect && correctMap(q)[opt.id] == label) } }
        }
        return DistributionDto(num, q.type, q.labels, buckets)
    }
    @Suppress("UNCHECKED_CAST")
    private fun correctIds(q: Question): Set<String> = (q.correct as? List<String>)?.toSet() ?: emptySet()
    @Suppress("UNCHECKED_CAST")
    private fun correctMap(q: Question): Map<String, String> = (q.correct as? Map<String, String>) ?: emptyMap()
    private fun publish() { broker.convertAndSend("/topic/exam", adminState()) }
}
