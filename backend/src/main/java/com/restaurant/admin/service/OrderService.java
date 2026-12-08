package com.restaurant.admin.service;

import com.restaurant.admin.dto.CreateOrderItemRequest;
import com.restaurant.admin.dto.CreateOrderRequest;
import com.restaurant.admin.dto.DashboardStatsDto;
import com.restaurant.admin.dto.FoodItemDto;
import com.restaurant.admin.dto.OrderDetailDto;
import com.restaurant.admin.dto.OrderItemDto;
import com.restaurant.admin.dto.OrderSummaryDto;
import com.restaurant.admin.entity.FoodItem;
import com.restaurant.admin.entity.Order;
import com.restaurant.admin.entity.OrderItem;
import com.restaurant.admin.entity.OrderStatus;
import com.restaurant.admin.entity.OrderType;
import com.restaurant.admin.exception.InvalidRequestException;
import com.restaurant.admin.exception.ResourceNotFoundException;
import com.restaurant.admin.repository.FoodItemRepository;
import com.restaurant.admin.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Business logic for querying, filtering, creating, and updating restaurant orders.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final FoodItemRepository foodItemRepository;

    public OrderService(OrderRepository orderRepository, FoodItemRepository foodItemRepository) {
        this.orderRepository = orderRepository;
        this.foodItemRepository = foodItemRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryDto> getOrders(String statusParam, String searchParam) {
        OrderStatus status = parseOptionalStatus(statusParam);
        String normalizedSearch = normalizeSearch(searchParam);

        return orderRepository.findByFilters(status, normalizedSearch)
                .stream()
                .map(this::toSummaryDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryDto> getOrdersByStatus(String statusParam) {
        if (statusParam == null || statusParam.isBlank()) {
            throw new InvalidRequestException("Order status must not be blank");
        }
        if ("ALL".equalsIgnoreCase(statusParam.trim())) {
            return orderRepository.findByFilters(null, null)
                    .stream()
                    .map(this::toSummaryDto)
                    .toList();
        }
        OrderStatus status = OrderStatus.fromString(statusParam);
        return orderRepository.findByStatusOrderByOrderDateDescIdDesc(status)
                .stream()
                .map(this::toSummaryDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderDetailDto getOrderById(Long id) {
        Order order = orderRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return toDetailDto(order);
    }

    @Transactional
    public OrderDetailDto updateOrderStatus(Long id, OrderStatus newStatus) {
        if (newStatus == null) {
            throw new InvalidRequestException("Order status is required");
        }
        Order order = orderRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        order.setStatus(newStatus);
        Order savedOrder = orderRepository.saveAndFlush(order);
        return toDetailDto(savedOrder);
    }

    @Transactional
    public OrderDetailDto createOrder(CreateOrderRequest request) {
        Order order = new Order();
        order.setCustomerName(request.customerName().trim());
        order.setMobileNumber(request.mobileNumber().trim());
        order.setCustomerEmail(request.customerEmail() != null ? request.customerEmail().trim() : null);
        order.setOrderType(request.orderType() != null ? request.orderType() : OrderType.DELIVERY);
        order.setDeliveryAddress(request.deliveryAddress() != null ? request.deliveryAddress().trim() : null);
        order.setNotes(request.notes() != null ? request.notes().trim() : null);
        order.setStatus(OrderStatus.PENDING);

        for (CreateOrderItemRequest itemRequest : request.items()) {
            FoodItem foodItem = foodItemRepository.findById(itemRequest.foodItemId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Food item not found with id: " + itemRequest.foodItemId()
                    ));
            if (!foodItem.isAvailable()) {
                throw new InvalidRequestException(
                        "Food item '" + foodItem.getName() + "' is currently unavailable"
                );
            }
            order.addItem(new OrderItem(foodItem, itemRequest.quantity()));
        }

        order.recalculateTotal();
        Order saved = orderRepository.saveAndFlush(order);

        long displayNumber = saved.getId() < 1000 ? 1000 + saved.getId() : saved.getId();
        saved.setOrderCode("ORD-" + displayNumber);
        saved = orderRepository.saveAndFlush(saved);

        return toDetailDto(saved);
    }

    @Transactional(readOnly = true)
    public DashboardStatsDto getDashboardStats() {
        Map<OrderStatus, Long> statusCounts = new EnumMap<>(OrderStatus.class);
        for (OrderStatus status : OrderStatus.values()) {
            statusCounts.put(status, 0L);
        }

        long totalOrders = 0L;
        for (Object[] row : orderRepository.countOrdersByStatus()) {
            OrderStatus status = (OrderStatus) row[0];
            long count = ((Number) row[1]).longValue();
            statusCounts.put(status, count);
            totalOrders += count;
        }

        long activeOrders = statusCounts.get(OrderStatus.PENDING)
                + statusCounts.get(OrderStatus.CONFIRMED)
                + statusCounts.get(OrderStatus.PREPARING)
                + statusCounts.get(OrderStatus.READY);

        BigDecimal totalRevenue = orderRepository.sumActiveAndCompletedRevenue(OrderStatus.CANCELLED);
        BigDecimal deliveredRevenue = orderRepository.sumRevenueByStatus(OrderStatus.DELIVERED);

        return new DashboardStatsDto(
                totalOrders,
                activeOrders,
                totalRevenue != null ? totalRevenue : BigDecimal.ZERO,
                deliveredRevenue != null ? deliveredRevenue : BigDecimal.ZERO,
                statusCounts
        );
    }

    @Transactional(readOnly = true)
    public List<FoodItemDto> getAvailableMenuItems() {
        return foodItemRepository.findByAvailableTrueOrderByCategoryAscNameAsc()
                .stream()
                .map(item -> new FoodItemDto(
                        item.getId(),
                        item.getName(),
                        item.getCategory(),
                        item.getDescription(),
                        item.getPrice(),
                        item.isAvailable()
                ))
                .toList();
    }

    private OrderStatus parseOptionalStatus(String statusParam) {
        if (statusParam == null || statusParam.isBlank() || "ALL".equalsIgnoreCase(statusParam.trim())) {
            return null;
        }
        return OrderStatus.fromString(statusParam);
    }

    private String normalizeSearch(String searchParam) {
        if (searchParam == null) {
            return null;
        }
        String trimmed = searchParam.trim();
        if (trimmed.startsWith("#")) {
            trimmed = trimmed.substring(1).trim();
        }
        return trimmed.isEmpty() ? null : trimmed;
    }

    private OrderSummaryDto toSummaryDto(Order order) {
        int itemCount = order.getItems().stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();
        return new OrderSummaryDto(
                order.getId(),
                order.getOrderCode(),
                order.getCustomerName(),
                order.getMobileNumber(),
                order.getOrderType(),
                order.getTotalAmount(),
                order.getStatus(),
                itemCount,
                order.getOrderDate(),
                order.getUpdatedAt()
        );
    }

    private OrderDetailDto toDetailDto(Order order) {
        List<OrderItemDto> itemDtos = order.getItems().stream()
                .map(item -> new OrderItemDto(
                        item.getId(),
                        item.getFoodItem() != null ? item.getFoodItem().getId() : null,
                        item.getItemName(),
                        item.getFoodItem() != null ? item.getFoodItem().getCategory() : "Menu",
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();

        return new OrderDetailDto(
                order.getId(),
                order.getOrderCode(),
                order.getCustomerName(),
                order.getMobileNumber(),
                order.getCustomerEmail(),
                order.getOrderType(),
                order.getDeliveryAddress(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getNotes(),
                order.getOrderDate(),
                order.getUpdatedAt(),
                itemDtos
        );
    }
}
