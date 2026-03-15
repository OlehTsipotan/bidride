package com.bidride.controller

import com.bidride.entity.User
import com.bidride.entity.VehicleType
import com.bidride.service.LotService
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import java.math.BigDecimal

@Controller
class HomeController(private val lotService: LotService) {

    @GetMapping("/lots/history")
    fun history(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "12") size: Int,
        @AuthenticationPrincipal user: User?,
        model: Model
    ): String {
        val pageable = PageRequest.of(page, size, Sort.by("endsAt").descending())
        val lots = lotService.findEndedLots(pageable)
        model.addAttribute("lots", lots)
        model.addAttribute("currentUser", user)
        return "history"
    }

    @GetMapping("/")
    fun index(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "12") size: Int,
        @RequestParam(required = false) vehicleType: VehicleType?,
        @RequestParam(required = false) make: String?,
        @RequestParam(required = false) yearMin: Int?,
        @RequestParam(required = false) yearMax: Int?,
        @RequestParam(required = false) priceMin: BigDecimal?,
        @RequestParam(required = false) priceMax: BigDecimal?,
        @AuthenticationPrincipal user: User?,
        model: Model
    ): String {
        val pageable = PageRequest.of(page, size, Sort.by("createdAt").descending())

        val hasFilters = vehicleType != null || !make.isNullOrBlank() ||
            yearMin != null || yearMax != null || priceMin != null || priceMax != null

        val lots = if (hasFilters) {
            lotService.searchActiveLots(vehicleType, make, yearMin, yearMax, priceMin, priceMax, pageable)
        } else {
            lotService.findActiveLots(pageable)
        }

        model.addAttribute("lots", lots)
        model.addAttribute("currentUser", user)
        model.addAttribute("vehicleType", vehicleType)
        model.addAttribute("make", make ?: "")
        model.addAttribute("yearMin", yearMin)
        model.addAttribute("yearMax", yearMax)
        model.addAttribute("priceMin", priceMin)
        model.addAttribute("priceMax", priceMax)
        return "index"
    }
}
