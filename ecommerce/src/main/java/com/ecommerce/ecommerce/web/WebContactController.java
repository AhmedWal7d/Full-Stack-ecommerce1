package com.ecommerce.ecommerce.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.ecommerce.site.ContactMessageService;
import com.ecommerce.ecommerce.web.dto.ContactSubmitRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/api/web", produces = MediaType.APPLICATION_JSON_VALUE)
public class WebContactController {

	private final ContactMessageService contactMessageService;

	public WebContactController(ContactMessageService contactMessageService) {
		this.contactMessageService = contactMessageService;
	}

	@PostMapping("/contact")
	@ResponseStatus(HttpStatus.CREATED)
	public void contact(@Valid @RequestBody ContactSubmitRequest body) {
		contactMessageService.submit(body);
	}
}
