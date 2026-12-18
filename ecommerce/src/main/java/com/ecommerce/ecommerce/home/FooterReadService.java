package com.ecommerce.ecommerce.home;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ecommerce.ecommerce.web.dto.FooterColumnDto;
import com.ecommerce.ecommerce.web.dto.FooterLinkDto;
import com.ecommerce.ecommerce.web.dto.WebFooterResponse;

@Service
public class FooterReadService {

	public WebFooterResponse loadFooter(String lang) {
		boolean ar = lang == null || !lang.equalsIgnoreCase("en");
		if (ar) {
			return new WebFooterResponse(
					"سجل للنشرة",
					"اشترك لمعرفة آخر العروض",
					"E-mail (ex@gmail.com)",
					List.of(
							new FooterColumnDto("عن الشركة", List.of(
									new FooterLinkDto("من نحن؟", "/about"),
									new FooterLinkDto("الفروع", "/stores"),
									new FooterLinkDto("بيع على راية", "/sell-on-raya"),
									new FooterLinkDto("راية بلس", "/raya-plus"))),
							new FooterColumnDto("خدمة العملاء", List.of(
									new FooterLinkDto("طلب/تتبع الصيانة", "/maintenance"),
									new FooterLinkDto("لايف شات", "/live-chat"),
									new FooterLinkDto("اتصل بـ 19900", "/contact-19900"),
									new FooterLinkDto("الأسئلة الشائعة", "/faq"),
									new FooterLinkDto("تواصل معنا", "/contact"))),
							new FooterColumnDto("المزيد", List.of(
									new FooterLinkDto("عروض تقسيطى", "/installment-offers"),
									new FooterLinkDto("شروط و أحكام تقسيطى", "/installment-terms"),
									new FooterLinkDto("سياسة الاستبدال والاسترجاع", "/returns-policy"))),
							new FooterColumnDto("قانوني", List.of(
									new FooterLinkDto("الشروط و الأحكام", "/terms"),
									new FooterLinkDto("سياسة الخصوصية", "/privacy")))),
					"© 2021 - راية شوب | جميع الحقوق محفوظة");
		}
		return new WebFooterResponse(
				"Newsletter",
				"Subscribe for the latest offers",
				"E-mail (ex@gmail.com)",
				List.of(
						new FooterColumnDto("About", List.of(
								new FooterLinkDto("Who we are", "/about"),
								new FooterLinkDto("Branches", "/stores"),
								new FooterLinkDto("Sell on Raya", "/sell-on-raya"),
								new FooterLinkDto("Raya Plus", "/raya-plus"))),
						new FooterColumnDto("Customer service", List.of(
								new FooterLinkDto("Request / track maintenance", "/maintenance"),
								new FooterLinkDto("Live chat", "/live-chat"),
								new FooterLinkDto("Call 19900", "/contact-19900"),
								new FooterLinkDto("FAQ", "/faq"),
								new FooterLinkDto("Contact us", "/contact"))),
						new FooterColumnDto("More", List.of(
								new FooterLinkDto("Installment offers", "/installment-offers"),
								new FooterLinkDto("Installment T&Cs", "/installment-terms"),
								new FooterLinkDto("Return & exchange policy", "/returns-policy"))),
						new FooterColumnDto("Legal", List.of(
								new FooterLinkDto("Terms & conditions", "/terms"),
								new FooterLinkDto("Privacy policy", "/privacy")))),
				"© 2021 - Raya Shop | All rights reserved");
	}
}
