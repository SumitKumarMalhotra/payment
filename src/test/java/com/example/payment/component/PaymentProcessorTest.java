package com.example.payment.component;

import com.example.payment.model.PaymentRequest;
import com.example.payment.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentProcessorTest {

    @Test
    void processPayment_routesToCorrectGateway() {
        // ── ARRANGE: create fake (mock) PaymentService implementations ──
        PaymentService payPalMock = mock(PaymentService.class);
        PaymentService stripeMock = mock(PaymentService.class);

        // Build the Map exactly as Spring would build it from @Service bean names
        Map<String, PaymentService> services = Map.of(
                "PAYPAL", payPalMock,
                "STRIPE", stripeMock
        );

        PaymentProcessor processor = new PaymentProcessor(services);
        PaymentRequest request = new PaymentRequest(150.0, "USD", "Test order");

        // ── ACT: call processPayment with "PAYPAL" ──
        processor.processPayment("PAYPAL", request);

        // ── ASSERT: PayPal's process() was called EXACTLY ONCE with this request ──
        verify(payPalMock, times(1)).process(request);

        // ── ASSERT: Stripe was NEVER called — proves no wrong-routing ──
        verify(stripeMock, never()).process(any());
    }

    @Test
    void processPayment_throwsExceptionForUnknownGateway() {
        Map<String, PaymentService> services = Map.of(
                "PAYPAL", mock(PaymentService.class)
        );
        PaymentProcessor processor = new PaymentProcessor(services);
        PaymentRequest request = new PaymentRequest(100.0, "USD", "Order");

        // ── ASSERT: calling with "BITCOIN" (not registered) throws ──
        assertThrows(IllegalArgumentException.class, () ->
                processor.processPayment("BITCOIN", request)
        );
    }
}
