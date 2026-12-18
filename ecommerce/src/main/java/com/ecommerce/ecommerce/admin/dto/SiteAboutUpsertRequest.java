package com.ecommerce.ecommerce.admin.dto;

import jakarta.validation.constraints.NotBlank;

public record SiteAboutUpsertRequest(
		@NotBlank String sectionTitleAr,
		@NotBlank String sectionTitleEn,
		@NotBlank String bodyAr,
		@NotBlank String bodyEn) {
}
