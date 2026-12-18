package com.ecommerce.ecommerce.admin;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(value = "/api/admin/uploads", produces = MediaType.APPLICATION_JSON_VALUE)
public class AdminUploadController {

	private final AdminImageUploadService adminImageUploadService;

	public AdminUploadController(AdminImageUploadService adminImageUploadService) {
		this.adminImageUploadService = adminImageUploadService;
	}

	@PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public Map<String, String> uploadImage(@RequestParam("file") MultipartFile file) {
		String url = adminImageUploadService.store(file);
		return Map.of("url", url);
	}
}
