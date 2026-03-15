package com.bidride.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "users")
class User(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(unique = true, nullable = false)
    var email: String = "",

    @Column(nullable = false)
    var name: String = "",

    var avatarUrl: String? = null,

    @Column(nullable = false, updatable = false)
    var createdAt: Instant = Instant.now()
)
