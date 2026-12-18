package com.ecommerce.ecommerce.home.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "ECOMMERCE_HOME_CATEGORY_TILES")
public class HomeCategoryTile {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "home_cat_seq")
	@SequenceGenerator(name = "home_cat_seq", sequenceName = "ECOM_HOME_CAT_SEQ", allocationSize = 1)
	@Column(name = "ID")
	private Long id;

	/** رابط التصنيف في المتجر (مثل {@code kitchen}) — بدونها يقع الرابط على تصنيف غير موجود. */
	@Column(name = "SLUG", length = 120)
	private String slug;

	@Column(name = "IMAGE_URL", nullable = false, length = 1024)
	private String imageUrl;

	@Column(name = "TITLE_AR", nullable = false, length = 255)
	private String titleAr;

	@Column(name = "TITLE_EN", nullable = false, length = 255)
	private String titleEn;

	@Column(name = "SORT_ORDER", nullable = false)
	private int sortOrder;

	@Column(name = "ACTIVE", nullable = false)
	private boolean active = true;

	public Long getId() {
		return id;
	}

	public String getSlug() {
		return slug;
	}

	public void setSlug(String slug) {
		this.slug = slug;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public String getTitleAr() {
		return titleAr;
	}

	public void setTitleAr(String titleAr) {
		this.titleAr = titleAr;
	}

	public String getTitleEn() {
		return titleEn;
	}

	public void setTitleEn(String titleEn) {
		this.titleEn = titleEn;
	}

	public int getSortOrder() {
		return sortOrder;
	}

	public void setSortOrder(int sortOrder) {
		this.sortOrder = sortOrder;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
