package com.bidride.service

import com.bidride.entity.*
import com.bidride.repository.LotImageRepository
import com.bidride.repository.LotRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.math.BigDecimal
import java.time.Duration
import java.time.Instant

@Service
class LotService(
    private val lotRepository: LotRepository,
    private val lotImageRepository: LotImageRepository,
    private val imageService: ImageService
) {

    fun findActiveLots(pageable: Pageable): Page<Lot> {
        return lotRepository.findByStatus(LotStatus.ACTIVE, pageable)
    }

    fun findEndedLots(pageable: Pageable): Page<Lot> {
        return lotRepository.findByStatus(LotStatus.ENDED, pageable)
    }

    fun findById(id: Long): Lot? = lotRepository.findById(id).orElse(null)

    fun findBySellerIdGrouped(sellerId: Long): Map<LotStatus, List<Lot>> {
        return lotRepository.findBySellerIdOrderByCreatedAtDesc(sellerId)
            .groupBy { it.status }
    }

    fun searchActiveLots(
        vehicleType: VehicleType?,
        make: String?,
        yearMin: Int?,
        yearMax: Int?,
        priceMin: BigDecimal?,
        priceMax: BigDecimal?,
        pageable: Pageable
    ): Page<Lot> {
        var spec = Specification.where<Lot> { root, _, cb ->
            cb.equal(root.get<LotStatus>("status"), LotStatus.ACTIVE)
        }

        if (vehicleType != null) {
            spec = spec.and { root, _, cb ->
                cb.equal(root.get<VehicleType>("vehicleType"), vehicleType)
            }
        }
        if (!make.isNullOrBlank()) {
            spec = spec.and { root, _, cb ->
                cb.like(cb.lower(root.get("make")), "%${make.lowercase()}%")
            }
        }
        if (yearMin != null) {
            spec = spec.and { root, _, cb ->
                cb.greaterThanOrEqualTo(root.get("year"), yearMin)
            }
        }
        if (yearMax != null) {
            spec = spec.and { root, _, cb ->
                cb.lessThanOrEqualTo(root.get("year"), yearMax)
            }
        }
        if (priceMin != null) {
            spec = spec.and { root, _, cb ->
                cb.greaterThanOrEqualTo(root.get("currentPrice"), priceMin)
            }
        }
        if (priceMax != null) {
            spec = spec.and { root, _, cb ->
                cb.lessThanOrEqualTo(root.get("currentPrice"), priceMax)
            }
        }

        return lotRepository.findAll(spec, pageable)
    }

    @Transactional
    fun createLot(
        seller: User,
        title: String,
        description: String,
        vehicleType: VehicleType,
        make: String,
        model: String,
        year: Int,
        mileage: Int?,
        vin: String?,
        startingPrice: BigDecimal,
        duration: String,
        photos: List<MultipartFile>
    ): Lot {
        val now = Instant.now()
        val dur = parseDuration(duration)
        val lot = Lot(
            seller = seller,
            title = title,
            description = description,
            vehicleType = vehicleType,
            make = make,
            model = model,
            year = year,
            mileage = mileage,
            vin = vin?.takeIf { it.isNotBlank() },
            startingPrice = startingPrice,
            currentPrice = startingPrice,
            status = LotStatus.ACTIVE,
            startsAt = now,
            endsAt = now.plus(dur),
            createdAt = now
        )

        val saved = lotRepository.save(lot)

        photos.filter { !it.isEmpty }.forEachIndexed { index, file ->
            val filename = imageService.save(file)
            lotImageRepository.save(LotImage(lot = saved, filename = filename, sortOrder = index))
        }

        return saved
    }

    private fun parseDuration(duration: String): Duration {
        val value = duration.dropLast(1).toLong()
        return when (duration.last()) {
            's' -> Duration.ofSeconds(value)
            'm' -> Duration.ofMinutes(value)
            'h' -> Duration.ofHours(value)
            'd' -> Duration.ofDays(value)
            else -> Duration.ofDays(value)
        }
    }

    @Transactional
    fun cancelLot(lotId: Long, userId: Long): Boolean {
        val lot = lotRepository.findById(lotId).orElse(null) ?: return false
        if (lot.seller.id != userId || lot.bidCount > 0 || lot.status != LotStatus.ACTIVE) return false
        lot.status = LotStatus.CANCELLED
        lotRepository.save(lot)
        return true
    }
}
