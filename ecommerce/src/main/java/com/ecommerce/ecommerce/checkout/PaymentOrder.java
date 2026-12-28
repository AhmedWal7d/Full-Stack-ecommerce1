package com.ecommerce.ecommerce.checkout;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * One checkout attempt. Created server-side before the customer leaves for the
 * gateway, and marked paid only by a verified gateway callback.
 */
@Entity
@Table(name = "ECOMMERCE_PAYMENT_ORDERS", uniqueConstraints = @UniqueConstraint(name = "UK_PAYMENT_REFERENCE", columnNames = "REFERENCE"))
public class PaymentOrder {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "payment_order_seq")
	@SequenceGenerator(name = "payment_order_seq", sequenceName = "ECOM_PAYMENT_ORDER_SEQ", allocationSize = 1)
	@Column(name = "ID")
	private Long id;

	/** Our public order reference, also sent to the gateway as merchant order id. */
	@Column(name = "REFERENCE", nullable = false, length = 40)
	private String reference;

	@Column(name = "USER_EMAIL", nullable = false, length = 255)
	private String userEmail;

	@Column(name = "AMOUNT_CENTS", nullable = false)
	private long amountCents;

	@Column(name = "CURRENCY", nullable = false, length = 3)
	private String currency = "EGP";

	@Enumerated(EnumType.STRING)
	@Column(name = "STATUS", nullable = false, length = 20)
	private PaymentOrderStatus status = PaymentOrderStatus.PENDING;

	/** Human-readable snapshot of what was bought (titles x quantity). */
	@Column(name = "ITEMS_TEXT", length = 2000)
	private String itemsText;

	@Column(name = "GATEWAY", length = 20)
	private String gateway;

	/** "paymob" when real test/live keys are configured, "sandbox-simulation" when they are not. */
	@Column(name = "MODE", length = 30)
	private String mode;

	@Column(name = "PAYMOB_INTENTION_ID", length = 80)
	private String paymobIntentionId;

	@Column(name = "PAYMOB_ORDER_ID")
	private Long paymobOrderId;

	@Column(name = "PAYMOB_TRANSACTION_ID")
	private Long paymobTransactionId;

	@Column(name = "CREATED_AT", nullable = false)
	private Instant createdAt = Instant.now();

	@Column(name = "PAID_AT")
	private Instant paidAt;

	public Long getId() {
		return id;
	}

	public String getReference() {
		return reference;
	}

	public void setReference(String reference) {
		this.reference = reference;
	}

	public String getUserEmail() {
		return userEmail;
	}

	public void setUserEmail(String userEmail) {
		this.userEmail = userEmail;
	}

	public long getAmountCents() {
		return amountCents;
	}

	public void setAmountCents(long amountCents) {
		this.amountCents = amountCents;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public PaymentOrderStatus getStatus() {
		return status;
	}

	public void setStatus(PaymentOrderStatus status) {
		this.status = status;
	}

	public String getItemsText() {
		return itemsText;
	}

	public void setItemsText(String itemsText) {
		this.itemsText = itemsText;
	}

	public String getGateway() {
		return gateway;
	}

	public void setGateway(String gateway) {
		this.gateway = gateway;
	}

	public String getMode() {
		return mode;
	}

	public void setMode(String mode) {
		this.mode = mode;
	}

	public String getPaymobIntentionId() {
		return paymobIntentionId;
	}

	public void setPaymobIntentionId(String paymobIntentionId) {
		this.paymobIntentionId = paymobIntentionId;
	}

	public Long getPaymobOrderId() {
		return paymobOrderId;
	}

	public void setPaymobOrderId(Long paymobOrderId) {
		this.paymobOrderId = paymobOrderId;
	}

	public Long getPaymobTransactionId() {
		return paymobTransactionId;
	}

	public void setPaymobTransactionId(Long paymobTransactionId) {
		this.paymobTransactionId = paymobTransactionId;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public Instant getPaidAt() {
		return paidAt;
	}

	public void setPaidAt(Instant paidAt) {
		this.paidAt = paidAt;
	}
}
