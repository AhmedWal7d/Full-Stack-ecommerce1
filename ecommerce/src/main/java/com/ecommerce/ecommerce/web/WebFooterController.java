package com.ecommerce.ecommerce.web;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.ecommerce.home.FooterReadService;
import com.ecommerce.ecommerce.web.dto.WebFooterResponse;

@RestController
@RequestMapping(value = "/api/web", produces = MediaType.APPLICATION_JSON_VALUE)
public class WebFooterController {

	private final FooterReadService footerReadService;

	public WebFooterController(FooterReadService footerReadService) {
		this.footerReadService = footerReadService;
	}

	/** تذييل الصفحة حسب اللغة: ar | en */
	@GetMapping("/footer")
	public WebFooterResponse footer(@RequestParam(name = "lang", defaultValue = "ar") String lang) {
		return footerReadService.loadFooter(lang);
	}
}
