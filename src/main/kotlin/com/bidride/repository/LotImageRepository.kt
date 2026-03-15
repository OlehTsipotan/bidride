package com.bidride.repository

import com.bidride.entity.LotImage
import org.springframework.data.jpa.repository.JpaRepository

interface LotImageRepository : JpaRepository<LotImage, Long> {
    fun findByLotIdOrderBySortOrder(lotId: Long): List<LotImage>
}
