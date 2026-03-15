package com.bidride.service

import com.bidride.entity.LotStatus
import com.bidride.repository.BidRepository
import com.bidride.repository.LotRepository
import org.slf4j.LoggerFactory
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class AuctionExpiryService(
    private val lotRepository: LotRepository,
    private val bidRepository: BidRepository,
    private val messagingTemplate: SimpMessagingTemplate
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(fixedRate = 30_000)
    @Transactional
    fun expireAuctions() {
        val expired = lotRepository.findByStatusAndEndsAtBefore(LotStatus.ACTIVE, Instant.now())
        for (lot in expired) {
            lot.status = LotStatus.ENDED

            val topBid = bidRepository.findByLotIdOrderByAmountDesc(lot.id).firstOrNull()
            if (topBid != null) {
                lot.winner = topBid.bidder
            }

            lotRepository.save(lot)
            log.info("Auction ended: lot={} winner={}", lot.id, lot.winner?.email ?: "none")

            messagingTemplate.convertAndSend("/topic/lots/${lot.id}", mapOf(
                "type" to "AUCTION_ENDED",
                "winnerName" to (lot.winner?.name ?: ""),
                "finalPrice" to lot.currentPrice.toPlainString()
            ))
        }
    }
}
