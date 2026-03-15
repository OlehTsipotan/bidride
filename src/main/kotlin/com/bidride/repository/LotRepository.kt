package com.bidride.repository

import com.bidride.entity.Lot
import com.bidride.entity.LotStatus
import jakarta.persistence.LockModeType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query

interface LotRepository : JpaRepository<Lot, Long>, JpaSpecificationExecutor<Lot> {

    fun findByStatus(status: LotStatus, pageable: Pageable): Page<Lot>

    fun findBySellerIdOrderByCreatedAtDesc(sellerId: Long): List<Lot>

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM Lot l WHERE l.id = :id")
    fun findByIdForUpdate(id: Long): Lot?

    fun findByStatusAndEndsAtBefore(status: LotStatus, endsAt: java.time.Instant): List<Lot>
}
