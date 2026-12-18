package com.ecommerce.ecommerce.web;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.ecommerce.site.SiteAboutService;
import com.ecommerce.ecommerce.web.dto.WebAboutResponse;

@RestController
@RequestMapping(value = "/api/web", produces = MediaType.APPLICATION_JSON_VALUE)
public class WebAboutController {

	private final SiteAboutService siteAboutService;

	public WebAboutController(SiteAboutService siteAboutService) {
		this.siteAboutService = siteAboutService;
	}

	/** «من نحن» حسب اللغة (ar | en). */
	@GetMapping("/about")
	public WebAboutResponse about(@RequestParam(name = "lang", defaultValue = "ar") String lang) {
		return siteAboutService.forWeb(lang);
	}
}
