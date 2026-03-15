package com.bidride.controller

import com.bidride.service.ImageService
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
class ImageController(private val imageService: ImageService) {

    @GetMapping("/images")
    fun image(@RequestParam key: String): String {
        val url = imageService.getPresignedUrl(key)
        return "redirect:$url"
    }
}
