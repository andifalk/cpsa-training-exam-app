package com.example.cpsa

import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.util.concurrent.ConcurrentHashMap

@Service
class UserStore(private val encoder: PasswordEncoder, @Value("\${app.trainer.username}") trainerName: String, @Value("\${app.trainer.password}") trainerPassword: String) : UserDetailsService {
    private data class StoredUser(val username: String, val hash: String, val roles: List<String>)
    private val users = ConcurrentHashMap<String, StoredUser>()
    init { users[trainerName.lowercase()] = StoredUser(trainerName, encodePassword(trainerPassword), listOf("ADMIN")) }
    fun register(username: String, password: String): UserDto {
        require(username.length in 3..50) { "Benutzername muss 3 bis 50 Zeichen lang sein." }
        require(password.length >= 6) { "Passwort muss mindestens 6 Zeichen lang sein." }
        val key = username.lowercase()
        val created = users.putIfAbsent(key, StoredUser(username, encodePassword(password), listOf("USER")))
        require(created == null) { "Benutzername ist bereits vergeben." }
        return UserDto(username, listOf("USER"))
    }
    fun userCount(): Int = users.values.count { it.roles.contains("USER") }
    override fun loadUserByUsername(username: String): UserDetails {
        val u = users[username.lowercase()] ?: throw UsernameNotFoundException(username)
        return User.withUsername(u.username).password(u.hash).roles(*u.roles.toTypedArray()).build()
    }
    private fun encodePassword(password: String): String = requireNotNull(encoder.encode(password)) { "Password encoder returned null." }
}
