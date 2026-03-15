package com.bidride.controller

import com.bidride.entity.User
import com.bidride.service.BidService
import com.bidride.service.LotService
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
class MyController(
    private val lotService: LotService,
    private val bidService: BidService
) {

    @GetMapping("/my/lots")
    fun myLots(@AuthenticationPrincipal user: User, model: Model): String {
        val grouped = lotService.findBySellerIdGrouped(user.id)
        model.addAttribute("lotsGrouped", grouped)
        model.addAttribute("currentUser", user)
        return "my-lots"
    }

    @PostMapping("/my/lots/{id}/cancel")
    fun cancelLot(
        @PathVariable id: Long,
        @AuthenticationPrincipal user: User,
        redirectAttributes: RedirectAttributes
    ): String {
        if (lotService.cancelLot(id, user.id)) {
            redirectAttributes.addFlashAttribute("success", "Lot cancelled")
        } else {
            redirectAttributes.addFlashAttribute("error", "Cannot cancel this lot")
        }
        return "redirect:/my/lots"
    }

    @GetMapping("/my/bids")
    fun myBids(@AuthenticationPrincipal user: User, model: Model): String {
        val bids = bidService.findByBidderId(user.id)
        val lotIds = bidService.findLotIdsForBidder(user.id)
        val lots = lotIds.mapNotNull { lotService.findById(it) }

        val bidsByLot = bids.groupBy { it.lot.id }
        val lotBidInfo = lots.map { lot ->
            val myBids = bidsByLot[lot.id] ?: emptyList()
            val myMaxBid = myBids.maxByOrNull { it.amount }?.amount
            val isWinning = myMaxBid != null && myMaxBid == lot.currentPrice
            mapOf(
                "lot" to lot,
                "myMaxBid" to myMaxBid,
                "isWinning" to isWinning
            )
        }

        model.addAttribute("lotBidInfo", lotBidInfo)
        model.addAttribute("currentUser", user)
        return "my-bids"
    }
}
