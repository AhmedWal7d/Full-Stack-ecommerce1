package com.ecommerce.ecommerce.web.dto;

import java.util.List;

public record FooterColumnDto(String title, List<FooterLinkDto> links) {
}
