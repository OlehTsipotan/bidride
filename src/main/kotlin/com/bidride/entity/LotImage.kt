package com.bidride.entity

import jakarta.persistence.*

@Entity
@Table(name = "lot_images")
class LotImage(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lot_id", nullable = false)
    var lot: Lot = Lot(),

    @Column(nullable = false)
    var filename: String = "",

    @Column(nullable = false)
    var sortOrder: Int = 0
)
