package com.bidride.service

import com.bidride.entity.Bid
import com.bidride.entity.LotStatus
import com.bidride.entity.User
import com.bidride.repository.BidRepository
import com.bidride.repository.LotRepository
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.Instant

@Service
class BidService(
    private val bidRepository: BidRepository,
    private val lotRepository: LotRepository,
    private val messagingTemplate: SimpMessagingTemplate
) {

    fun findByLotId(lotId: Long): List<Bid> = bidRepository.findByLotIdOrderByAmountDesc(lotId)

    fun findByBidderId(bidderId: Long): List<Bid> = bidRepository.findByBidderIdOrderByCreatedAtDesc(bidderId)

    fun findLotIdsForBidder(bidderId: Long): List<Long> = bidRepository.findDistinctLotIdsByBidderId(bidderId)

    @Transactional
    fun placeBid(lotId: Long, bidder: User, amount: BigDecimal): BidResult {
        val lot = lotRepository.findByIdForUpdate(lotId) ?: return BidResult.NotFound

        if (lot.status != LotStatus.ACTIVE) return BidResult.NotActive
        if (lot.endsAt.isBefore(Instant.now())) return BidResult.NotActive
        if (lot.seller.id == bidder.id) return BidResult.OwnLot
        if (amount <= lot.currentPrice) return BidResult.TooLow(lot.currentPrice)

        val bid = Bid(lot = lot, bidder = bidder, amount = amount, createdAt = Instant.now())
        bidRepository.save(bid)

        lot.currentPrice = amount
        lot.bidCount += 1
        lotRepository.save(lot)

        messagingTemplate.convertAndSend("/topic/lots/$lotId", mapOf(
            "type" to "NEW_BID",
            "amount" to amount.toPlainString(),
            "bidderName" to bidder.name,
            "bidCount" to lot.bidCount,
            "timestamp" to bid.createdAt.toString()
        ))

        return BidResult.Success(bid)
    }

    sealed class BidResult {
        data class Success(val bid: Bid) : BidResult()
        data object NotFound : BidResult()
        data object NotActive : BidResult()
        data object OwnLot : BidResult()
        data class TooLow(val currentPrice: BigDecimal) : BidResult()
    }
}
