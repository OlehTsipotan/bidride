package com.bidride.controller

import com.bidride.entity.User
import com.bidride.entity.VehicleType
import com.bidride.service.BidService
import com.bidride.service.LotService
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import java.math.BigDecimal

@Controller
class LotController(
    private val lotService: LotService,
    private val bidService: BidService
) {

    @GetMapping("/lots/{id}")
    fun lotDetail(
        @PathVariable id: Long,
        @AuthenticationPrincipal user: User?,
        model: Model
    ): String {
        val lot = lotService.findById(id) ?: return "redirect:/"
        val bids = bidService.findByLotId(id)

        model.addAttribute("lot", lot)
        model.addAttribute("bids", bids)
        model.addAttribute("currentUser", user)
        return "lot-detail"
    }

    @GetMapping("/lots/new")
    fun newLotForm(@AuthenticationPrincipal user: User, model: Model): String {
        model.addAttribute("currentUser", user)
        return "lot-form"
    }

    @PostMapping("/lots/new")
    fun createLot(
        @AuthenticationPrincipal user: User,
        @RequestParam title: String,
        @RequestParam description: String,
        @RequestParam vehicleType: VehicleType,
        @RequestParam make: String,
        @RequestParam("model") vehicleModel: String,
        @RequestParam year: Int,
        @RequestParam(required = false) mileage: Int?,
        @RequestParam(required = false) vin: String?,
        @RequestParam startingPrice: BigDecimal,
        @RequestParam duration: String,
        @RequestParam(required = false) photos: List<MultipartFile>?,
        redirectAttributes: RedirectAttributes
    ): String {
        val lot = lotService.createLot(
            seller = user,
            title = title,
            description = description,
            vehicleType = vehicleType,
            make = make,
            model = vehicleModel,
            year = year,
            mileage = mileage,
            vin = vin,
            startingPrice = startingPrice,
            duration = duration,
            photos = photos ?: emptyList()
        )
        return "redirect:/lots/${lot.id}"
    }

    @PostMapping("/lots/{id}/bid")
    fun placeBid(
        @PathVariable id: Long,
        @AuthenticationPrincipal user: User,
        @RequestParam amount: BigDecimal,
        redirectAttributes: RedirectAttributes
    ): String {
        when (val result = bidService.placeBid(id, user, amount)) {
            is BidService.BidResult.Success ->
                redirectAttributes.addFlashAttribute("success", "Bid placed successfully!")
            is BidService.BidResult.TooLow ->
                redirectAttributes.addFlashAttribute("error", "Bid must be higher than ${result.currentPrice}")
            is BidService.BidResult.OwnLot ->
                redirectAttributes.addFlashAttribute("error", "You cannot bid on your own lot")
            is BidService.BidResult.NotActive ->
                redirectAttributes.addFlashAttribute("error", "This auction is no longer active")
            is BidService.BidResult.NotFound ->
                redirectAttributes.addFlashAttribute("error", "Lot not found")
        }
        return "redirect:/lots/$id"
    }
}
