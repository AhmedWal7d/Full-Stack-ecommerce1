package com.ecommerce.ecommerce.web.dto;

import java.util.List;

/** تذييل الصفحة: نشرة + أعمدة روابط + شريط حقوق. */
public record WebFooterResponse(
		String newsletterTitle,
		String newsletterHint,
		String emailPlaceholder,
		List<FooterColumnDto> columns,
		String copyrightLine) {
}
