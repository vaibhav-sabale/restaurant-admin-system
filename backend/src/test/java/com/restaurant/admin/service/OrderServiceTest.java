package com.restaurant.admin.service;

import com.restaurant.admin.dto.DashboardStatsDto;
import com.restaurant.admin.dto.OrderDetailDto;
import com.restaurant.admin.entity.OrderStatus;
import com.restaurant.admin.exception.InvalidRequestException;
import com.restaurant.admin.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Test
    void dashboardStatsShouldIncludeAllStatusKeysAndAccurateTotals() {
        DashboardStatsDto stats = orderService.getDashboardStats();

        assertThat(stats.totalOrders()).isEqualTo(10L);
        assertThat(stats.statusCounts()).containsKeys(OrderStatus.values());
        assertThat(stats.statusCounts().get(OrderStatus.PENDING)).isEqualTo(2L);
        assertThat(stats.statusCounts().get(OrderStatus.CONFIRMED)).isEqualTo(1L);
        assertThat(stats.statusCounts().get(OrderStatus.PREPARING)).isEqualTo(2L);
        assertThat(stats.statusCounts().get(OrderStatus.READY)).isEqualTo(2L);
        assertThat(stats.statusCounts().get(OrderStatus.DELIVERED)).isEqualTo(2L);
        assertThat(stats.statusCounts().get(OrderStatus.CANCELLED)).isEqualTo(1L);
        assertThat(stats.activeOrders()).isEqualTo(7L);
    }

    @Test
    void updatingStatusShouldPersistAndReturnUpdatedDetails() {
        var orders = orderService.getOrders("PENDING", "ORD-1001");
        assertThat(orders).hasSize(1);

        OrderDetailDto updated = orderService.updateOrderStatus(orders.get(0).id(), OrderStatus.DELIVERED);
        assertThat(updated.status()).isEqualTo(OrderStatus.DELIVERED);

        OrderDetailDto reloaded = orderService.getOrderById(orders.get(0).id());
        assertThat(reloaded.status()).isEqualTo(OrderStatus.DELIVERED);
    }

    @Test
    void shouldThrowAppropriateExceptionsForInvalidInputs() {
        assertThatThrownBy(() -> orderService.getOrderById(-1L))
                .isInstanceOf(ResourceNotFoundException.class);

        assertThatThrownBy(() -> orderService.getOrdersByStatus(" "))
                .isInstanceOf(InvalidRequestException.class);

        assertThatThrownBy(() -> orderService.updateOrderStatus(1L, null))
                .isInstanceOf(InvalidRequestException.class);
    }
}
