package com.ecommerce.ecommerce.checkout;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {

	Optional<PaymentOrder> findByReference(String reference);

	Optional<PaymentOrder> findByPaymobOrderId(Long paymobOrderId);
}
