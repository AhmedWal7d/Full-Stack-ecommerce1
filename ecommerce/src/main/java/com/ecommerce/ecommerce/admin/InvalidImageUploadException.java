package com.ecommerce.ecommerce.admin;

/** Invalid or unsupported admin image upload (multipart). */
public class InvalidImageUploadException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private final String bilingualMessage;

	public InvalidImageUploadException(String bilingualMessage) {
		super(bilingualMessage);
		this.bilingualMessage = bilingualMessage;
	}

	public String getBilingualMessage() {
		return bilingualMessage;
	}
}
