package com.example.order;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private PaymentGateway gateway;

    @InjectMocks
    private OrderService orderService;

    @Test
    void checkout_shouldReturnPaidOrder_whenPaymentSucceeds() {
        when(gateway.charge("CUST-1", 20.0)).thenReturn(true);

        Order order = orderService.checkout("CUST-1", 2, 10.0);

        assertEquals("CUST-1", order.getCustomerId());
        assertEquals(20.0, order.getTotal());
        assertEquals("PAID", order.getStatus());

        verify(gateway).charge("CUST-1", 20.0);
    }

    @Test
    void checkout_shouldReturnFailedOrder_whenPaymentFails() {
        when(gateway.charge("CUST-2", 20.0)).thenReturn(false);

        Order order = orderService.checkout("CUST-2", 2, 10.0);

        assertEquals("FAILED", order.getStatus());

        verify(gateway).charge("CUST-2", 20.0);
    }

    @Test
    void checkout_shouldThrowException_whenCustomerIdIsBlank() {
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.checkout("", 2, 10.0);
        });

        verifyNoInteractions(gateway);
    }

    @Test
    void checkout_shouldThrowException_whenQuantityIsNegative() {
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.checkout("CUST-3", -2, 10.0);
        });

        verifyNoInteractions(gateway);
    }

    @Test
    void checkout_shouldThrowException_whenUnitPriceIsZero() {
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.checkout("CUST-4", 2, 0.0);
        });

        verifyNoInteractions(gateway);
    }

    @Test
    void checkout_shouldApplyTenPercentDiscount_whenSubtotalIsGreaterThan100() {
        when(gateway.charge("CUST-5", 180.0)).thenReturn(true);

        Order order = orderService.checkout("CUST-5", 20, 10.0);

        assertEquals(180.0, order.getTotal());
        assertEquals("PAID", order.getStatus());

        verify(gateway).charge("CUST-5", 180.0);
    }

    @Test
    void findById_shouldReturnOrder_whenOrderExists() {
        when(gateway.charge("CUST-6", 20.0)).thenReturn(true);

        Order createdOrder = orderService.checkout("CUST-6", 2, 10.0);

        Order foundOrder = orderService.findById(createdOrder.getId())
                .orElseThrow();

        assertEquals(createdOrder.getId(), foundOrder.getId());
        assertEquals("CUST-6", foundOrder.getCustomerId());
        assertEquals(20.0, foundOrder.getTotal());
    }

    @Test
    void findById_shouldReturnEmpty_whenOrderDoesNotExist() {
        assertTrue(orderService.findById("UNKNOWN-ID").isEmpty());
    }

    @Test
    void checkout_shouldThrowException_whenQuantityIsZero() {
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.checkout("CUST-7", 0, 10.0);
        });

        verifyNoInteractions(gateway);
    }

    @Test
    void checkout_shouldNotApplyDiscount_whenSubtotalIsExactly100() {
        when(gateway.charge("CUST-8", 100.0)).thenReturn(true);

        Order order = orderService.checkout("CUST-8", 10, 10.0);

        assertEquals(100.0, order.getTotal());

        verify(gateway).charge("CUST-8", 100.0);
    }

    @Test
    void checkout_shouldThrowException_whenUnitPriceIsNegative() {
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.checkout("CUST-9", 2, -10.0);
        });

        verifyNoInteractions(gateway);
    }
}