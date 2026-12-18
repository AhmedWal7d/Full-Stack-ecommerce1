package com.ecommerce.ecommerce.site;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.ecommerce.admin.ContentNotFoundException;
import com.ecommerce.ecommerce.admin.dto.ContactMessageAdminDto;
import com.ecommerce.ecommerce.site.entity.ContactMessage;
import com.ecommerce.ecommerce.site.repository.ContactMessageRepository;
import com.ecommerce.ecommerce.web.dto.ContactSubmitRequest;

@Service
public class ContactMessageService {

	private final ContactMessageRepository contactMessageRepository;

	public ContactMessageService(ContactMessageRepository contactMessageRepository) {
		this.contactMessageRepository = contactMessageRepository;
	}

	@Transactional
	public void submit(ContactSubmitRequest r) {
		ContactMessage m = new ContactMessage();
		m.setName(r.name().trim());
		m.setEmail(r.email().trim());
		m.setPhone(trimToNull(r.phone()));
		m.setSubject(trimToNull(r.subject()));
		m.setMessage(r.message().trim());
		m.setRead(false);
		contactMessageRepository.save(m);
	}

	@Transactional(readOnly = true)
	public List<ContactMessageAdminDto> listForAdmin() {
		return contactMessageRepository.findAllByOrderByCreatedAtDesc().stream()
				.map(ContactMessageService::toDto)
				.toList();
	}

	@Transactional
	public ContactMessageAdminDto setRead(long id, boolean read) {
		ContactMessage m = contactMessageRepository.findById(id).orElseThrow(ContentNotFoundException::new);
		m.setRead(read);
		return toDto(contactMessageRepository.save(m));
	}

	private static ContactMessageAdminDto toDto(ContactMessage m) {
		return new ContactMessageAdminDto(
				m.getId(),
				m.getCreatedAt(),
				m.getName(),
				m.getEmail(),
				m.getPhone(),
				m.getSubject(),
				m.getMessage(),
				m.isRead());
	}

	private static String trimToNull(String s) {
		if (s == null) {
			return null;
		}
		String t = s.trim();
		return t.isEmpty() ? null : t;
	}
}
