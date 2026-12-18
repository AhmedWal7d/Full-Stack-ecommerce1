package com.ecommerce.ecommerce.admin;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.ecommerce.admin.dto.ContactMessageAdminDto;
import com.ecommerce.ecommerce.admin.dto.ContactMessageReadPatchRequest;
import com.ecommerce.ecommerce.site.ContactMessageService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/api/admin/contact-messages", produces = MediaType.APPLICATION_JSON_VALUE)
public class AdminContactMessageController {

	private final ContactMessageService contactMessageService;

	public AdminContactMessageController(ContactMessageService contactMessageService) {
		this.contactMessageService = contactMessageService;
	}

	@GetMapping
	public List<ContactMessageAdminDto> list(@RequestParam(name = "lang", required = false) String lang) {
		return contactMessageService.listForAdmin();
	}

	@PutMapping("/{id}/read")
	public ContactMessageAdminDto setRead(
			@PathVariable long id,
			@RequestParam(name = "lang", required = false) String lang,
			@Valid @RequestBody ContactMessageReadPatchRequest body) {
		return contactMessageService.setRead(id, body.read());
	}
}
