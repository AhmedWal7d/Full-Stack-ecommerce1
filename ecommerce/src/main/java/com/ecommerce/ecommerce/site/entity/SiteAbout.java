package com.ecommerce.ecommerce.site.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

@Entity
@Table(name = "ECOMMERCE_SITE_ABOUT")
public class SiteAbout {

	public static final long SINGLETON_ID = 1L;

	@Id
	@Column(name = "ID")
	private Long id = SINGLETON_ID;

	@Column(name = "SECTION_TITLE_AR", nullable = false, length = 255)
	private String sectionTitleAr = "من نحن";

	@Column(name = "SECTION_TITLE_EN", nullable = false, length = 255)
	private String sectionTitleEn = "About us";

	@Lob
	@Column(name = "BODY_AR", nullable = false)
	private String bodyAr = "";

	@Lob
	@Column(name = "BODY_EN", nullable = false)
	private String bodyEn = "";

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getSectionTitleAr() {
		return sectionTitleAr;
	}

	public void setSectionTitleAr(String sectionTitleAr) {
		this.sectionTitleAr = sectionTitleAr;
	}

	public String getSectionTitleEn() {
		return sectionTitleEn;
	}

	public void setSectionTitleEn(String sectionTitleEn) {
		this.sectionTitleEn = sectionTitleEn;
	}

	public String getBodyAr() {
		return bodyAr;
	}

	public void setBodyAr(String bodyAr) {
		this.bodyAr = bodyAr;
	}

	public String getBodyEn() {
		return bodyEn;
	}

	public void setBodyEn(String bodyEn) {
		this.bodyEn = bodyEn;
	}
}
