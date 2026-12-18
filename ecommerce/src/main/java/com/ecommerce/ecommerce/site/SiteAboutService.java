package com.ecommerce.ecommerce.site;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.ecommerce.admin.dto.SiteAboutUpsertRequest;
import com.ecommerce.ecommerce.site.entity.SiteAbout;
import com.ecommerce.ecommerce.site.repository.SiteAboutRepository;
import com.ecommerce.ecommerce.web.dto.WebAboutResponse;

@Service
public class SiteAboutService {

	private final SiteAboutRepository siteAboutRepository;

	public SiteAboutService(SiteAboutRepository siteAboutRepository) {
		this.siteAboutRepository = siteAboutRepository;
	}

	@Transactional(readOnly = true)
	public WebAboutResponse forWeb(String lang) {
		SiteAbout row = loadSingleton();
		boolean ar = lang == null || !lang.equalsIgnoreCase("en");
		if (ar) {
			return new WebAboutResponse(row.getSectionTitleAr(), row.getBodyAr());
		}
		return new WebAboutResponse(row.getSectionTitleEn(), row.getBodyEn());
	}

	@Transactional(readOnly = true)
	public SiteAbout loadSingleton() {
		return siteAboutRepository.findById(SiteAbout.SINGLETON_ID).orElseGet(this::createDefault);
	}

	@Transactional
	public SiteAbout upsert(SiteAboutUpsertRequest r) {
		SiteAbout row = siteAboutRepository.findById(SiteAbout.SINGLETON_ID).orElseGet(() -> {
			SiteAbout s = new SiteAbout();
			s.setId(SiteAbout.SINGLETON_ID);
			return s;
		});
		row.setSectionTitleAr(r.sectionTitleAr().trim());
		row.setSectionTitleEn(r.sectionTitleEn().trim());
		row.setBodyAr(r.bodyAr().trim());
		row.setBodyEn(r.bodyEn().trim());
		return siteAboutRepository.save(row);
	}

	private SiteAbout createDefault() {
		SiteAbout s = new SiteAbout();
		s.setId(SiteAbout.SINGLETON_ID);
		s.setSectionTitleAr("من نحن");
		s.setSectionTitleEn("About us");
		s.setBodyAr("نحن متجر راية للتجارة الإلكترونية. نقدم منتجات مختارة بعناية وخدمة عملاء على مدار الساعة.");
		s.setBodyEn("Raya Shop is your trusted online store. We curate quality products and support you every day.");
		return siteAboutRepository.save(s);
	}
}
