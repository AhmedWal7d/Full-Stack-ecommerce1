package com.ecommerce.ecommerce.admin;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.ecommerce.admin.dto.SiteAboutUpsertRequest;
import com.ecommerce.ecommerce.site.entity.SiteAbout;
import com.ecommerce.ecommerce.site.SiteAboutService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/api/admin/site/about", produces = MediaType.APPLICATION_JSON_VALUE)
public class AdminSiteAboutController {

	private final SiteAboutService siteAboutService;

	public AdminSiteAboutController(SiteAboutService siteAboutService) {
		this.siteAboutService = siteAboutService;
	}

	@GetMapping
	public SiteAbout get(@RequestParam(name = "lang", required = false) String lang) {
		return siteAboutService.loadSingleton();
	}

	@PutMapping
	public SiteAbout update(@RequestParam(name = "lang", required = false) String lang, @Valid @RequestBody SiteAboutUpsertRequest body) {
		return siteAboutService.upsert(body);
	}
}
