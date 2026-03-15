package com.bidride.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "lots")
class Lot(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seller_id", nullable = false)
    var seller: User = User(),

    @Column(nullable = false)
    var title: String = "",

    @Column(nullable = false, columnDefinition = "TEXT")
    var description: String = "",

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var vehicleType: VehicleType = VehicleType.CAR,

    @Column(nullable = false)
    var make: String = "",

    @Column(nullable = false)
    var model: String = "",

    @Column(nullable = false)
    var year: Int = 0,

    var mileage: Int? = null,

    var vin: String? = null,

    @Column(nullable = false, precision = 12, scale = 2)
    var startingPrice: BigDecimal = BigDecimal.ZERO,

    @Column(nullable = false, precision = 12, scale = 2)
    var currentPrice: BigDecimal = BigDecimal.ZERO,

    @Column(nullable = false)
    var bidCount: Int = 0,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: LotStatus = LotStatus.ACTIVE,

    @Column(nullable = false)
    var startsAt: Instant = Instant.now(),

    @Column(nullable = false)
    var endsAt: Instant = Instant.now(),

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "winner_id")
    var winner: User? = null,

    @Column(nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),

    @OneToMany(mappedBy = "lot", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("sortOrder ASC")
    var images: MutableList<LotImage> = mutableListOf(),

    @Version
    var version: Long = 0
)
