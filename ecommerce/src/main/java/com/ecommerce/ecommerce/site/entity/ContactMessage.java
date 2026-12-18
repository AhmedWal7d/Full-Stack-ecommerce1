package com.ecommerce.ecommerce.site.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "ECOMMERCE_CONTACT_MESSAGES")
public class ContactMessage {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "contact_msg_seq")
	@SequenceGenerator(name = "contact_msg_seq", sequenceName = "ECOM_CONTACT_MSG_SEQ", allocationSize = 1)
	@Column(name = "ID")
	private Long id;

	@Column(name = "CREATED_AT", nullable = false)
	private Instant createdAt = Instant.now();

	@Column(name = "NAME", nullable = false, length = 255)
	private String name;

	@Column(name = "EMAIL", nullable = false, length = 255)
	private String email;

	@Column(name = "PHONE", length = 64)
	private String phone;

	@Column(name = "SUBJECT", length = 255)
	private String subject;

	@Lob
	@Column(name = "MESSAGE", nullable = false)
	private String message;

	@Column(name = "READ_", nullable = false)
	private boolean read;

	public Long getId() {
		return id;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public boolean isRead() {
		return read;
	}

	public void setRead(boolean read) {
		this.read = read;
	}
}
