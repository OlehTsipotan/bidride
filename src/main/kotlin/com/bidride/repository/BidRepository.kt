package com.bidride.repository

import com.bidride.entity.Bid
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface BidRepository : JpaRepository<Bid, Long> {

    fun findByLotIdOrderByAmountDesc(lotId: Long): List<Bid>

    fun findByBidderIdOrderByCreatedAtDesc(bidderId: Long): List<Bid>

    @Query("SELECT DISTINCT b.lot.id FROM Bid b WHERE b.bidder.id = :bidderId")
    fun findDistinctLotIdsByBidderId(bidderId: Long): List<Long>
}
