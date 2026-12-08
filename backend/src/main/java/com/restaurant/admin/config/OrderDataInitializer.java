package com.restaurant.admin.config;

import com.restaurant.admin.entity.FoodItem;
import com.restaurant.admin.entity.Order;
import com.restaurant.admin.entity.OrderItem;
import com.restaurant.admin.entity.OrderStatus;
import com.restaurant.admin.entity.OrderType;
import com.restaurant.admin.repository.FoodItemRepository;
import com.restaurant.admin.repository.OrderRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Populates initial restaurant menu items and sample orders (INR pricing) when the database is empty.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class OrderDataInitializer implements CommandLineRunner {

    private final FoodItemRepository foodItemRepository;
    private final OrderRepository orderRepository;

    public OrderDataInitializer(FoodItemRepository foodItemRepository, OrderRepository orderRepository) {
        this.foodItemRepository = foodItemRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (foodItemRepository.count() > 0 || orderRepository.count() > 0) {
            return;
        }

        FoodItem risotto = foodItemRepository.save(new FoodItem(
                "Truffle Mushroom Risotto", "Mains",
                "Creamy Arborio rice with roasted wild mushrooms and parmesan",
                new BigDecimal("420.00"), true));
        FoodItem pizza = foodItemRepository.save(new FoodItem(
                "Wood-Fired Margherita Pizza", "Mains",
                "San Marzano tomatoes, fresh mozzarella, basil, and olive oil",
                new BigDecimal("340.00"), true));
        FoodItem calamari = foodItemRepository.save(new FoodItem(
                "Crispy Calamari", "Starters",
                "Lightly battered calamari rings with lemon garlic aioli",
                new BigDecimal("280.00"), true));
        FoodItem salmon = foodItemRepository.save(new FoodItem(
                "Herb Grilled Salmon", "Mains",
                "Atlantic salmon fillet with asparagus and citrus butter",
                new BigDecimal("540.00"), true));
        FoodItem salad = foodItemRepository.save(new FoodItem(
                "Classic Caesar Salad", "Starters",
                "Romaine hearts, sourdough croutons, shaved parmesan",
                new BigDecimal("240.00"), true));
        FoodItem fries = foodItemRepository.save(new FoodItem(
                "Garlic Parmesan Fries", "Sides",
                "Hand-cut fries tossed with roasted garlic and herbs",
                new BigDecimal("160.00"), true));
        FoodItem mangoFizz = foodItemRepository.save(new FoodItem(
                "Spiced Mango Fizz", "Beverages",
                "Fresh mango puree, lime, chili rim, and sparkling water",
                new BigDecimal("140.00"), true));
        FoodItem tiramisu = foodItemRepository.save(new FoodItem(
                "Tiramisu Classico", "Desserts",
                "Espresso-soaked ladyfingers layered with mascarpone cream",
                new BigDecimal("220.00"), true));
        FoodItem alfredo = foodItemRepository.save(new FoodItem(
                "Smoked Chicken Alfredo", "Mains",
                "Fettuccine tossed in aged parmesan cream with smoked chicken",
                new BigDecimal("410.00"), true));
        FoodItem coldBrew = foodItemRepository.save(new FoodItem(
                "Cold Brew Tonic", "Beverages",
                "Single-origin cold brew over artisanal tonic and orange peel",
                new BigDecimal("150.00"), true));

        LocalDateTime now = LocalDateTime.now();

        List<Order> seedOrders = List.of(
                buildOrder("ORD-1001", "Aarav Sharma", "+91-98201-44510", "aarav.sharma@example.com",
                        OrderType.DELIVERY, "42 Indiranagar 100ft Rd, Bengaluru", OrderStatus.PENDING,
                        "Please include extra chili flakes and napkins",
                        now.minusMinutes(18), now.minusMinutes(18),
                        List.of(new OrderItem(pizza, 2), new OrderItem(fries, 1), new OrderItem(mangoFizz, 1))),

                buildOrder("ORD-1002", "Maya Lin", "+91-98112-39144", "maya.lin@example.com",
                        OrderType.DINE_IN, "Table 12 - Patio", OrderStatus.PREPARING,
                        "Allergic to peanuts; no garnish on salad",
                        now.minusMinutes(35), now.minusMinutes(20),
                        List.of(new OrderItem(salmon, 1), new OrderItem(salad, 1), new OrderItem(tiramisu, 1))),

                buildOrder("ORD-1003", "Daniel Brooks", "+91-98450-84211", "daniel.brooks@example.com",
                        OrderType.TAKEAWAY, "Counter Pickup", OrderStatus.READY,
                        "Customer arriving in 5 minutes",
                        now.minusMinutes(48), now.minusMinutes(10),
                        List.of(new OrderItem(alfredo, 1), new OrderItem(coldBrew, 1), new OrderItem(fries, 1))),

                buildOrder("ORD-1004", "Priya Patel", "+91-98250-61977", "priya.patel@example.com",
                        OrderType.DELIVERY, "18 Koregaon Park, Lane 6, Pune", OrderStatus.CONFIRMED,
                        "Ring doorbell twice upon arrival",
                        now.minusHours(1), now.minusMinutes(45),
                        List.of(new OrderItem(risotto, 2), new OrderItem(calamari, 1), new OrderItem(coldBrew, 1))),

                buildOrder("ORD-1005", "Lucas Fernandez", "+91-98209-77420", "lucas.f@example.com",
                        OrderType.DELIVERY, "88 Marine Drive, Floor 3, Mumbai", OrderStatus.DELIVERED,
                        "Leave with security desk",
                        now.minusHours(3), now.minusHours(2),
                        List.of(new OrderItem(pizza, 2))),

                buildOrder("ORD-1006", "Sofia Chen", "+91-98104-90833", "sofia.chen@example.com",
                        OrderType.DINE_IN, "Table 4 - Main Hall", OrderStatus.DELIVERED,
                        "Birthday dessert candle requested",
                        now.minusHours(5), now.minusHours(4),
                        List.of(new OrderItem(salmon, 1), new OrderItem(tiramisu, 1))),

                buildOrder("ORD-1007", "Ethan Wright", "+91-98330-43266", "ethan.wright@example.com",
                        OrderType.TAKEAWAY, "Counter Pickup", OrderStatus.CANCELLED,
                        "Cancelled by customer prior to prep",
                        now.minusHours(6), now.minusHours(5),
                        List.of(new OrderItem(calamari, 1), new OrderItem(salad, 1))),

                buildOrder("ORD-1008", "Nadia Al-Mansoor", "+91-98400-51290", "nadia.m@example.com",
                        OrderType.DELIVERY, "14 Jubilee Hills Rd, Hyderabad", OrderStatus.PENDING,
                        "No ice in mango fizz",
                        now.minusMinutes(8), now.minusMinutes(8),
                        List.of(new OrderItem(risotto, 1), new OrderItem(alfredo, 1), new OrderItem(mangoFizz, 2))),

                buildOrder("ORD-1009", "Noah Kim", "+91-98711-68812", "noah.kim@example.com",
                        OrderType.DINE_IN, "Table 7 - Window", OrderStatus.PREPARING,
                        "Serve starter and mains together",
                        now.minusMinutes(27), now.minusMinutes(14),
                        List.of(new OrderItem(pizza, 1), new OrderItem(calamari, 1), new OrderItem(tiramisu, 1))),

                buildOrder("ORD-1010", "Elena Rostova", "+91-98180-32088", "elena.r@example.com",
                        OrderType.DELIVERY, "19 Hauz Khas Enclave, New Delhi", OrderStatus.READY,
                        "Gate code #4412",
                        now.minusMinutes(55), now.minusMinutes(7),
                        List.of(new OrderItem(salmon, 1), new OrderItem(pizza, 1)))
        );

        orderRepository.saveAll(seedOrders);
    }

    private Order buildOrder(
            String orderCode,
            String customerName,
            String mobileNumber,
            String customerEmail,
            OrderType orderType,
            String deliveryAddress,
            OrderStatus status,
            String notes,
            LocalDateTime orderDate,
            LocalDateTime updatedAt,
            List<OrderItem> items
    ) {
        Order order = new Order();
        order.setOrderCode(orderCode);
        order.setCustomerName(customerName);
        order.setMobileNumber(mobileNumber);
        order.setCustomerEmail(customerEmail);
        order.setOrderType(orderType);
        order.setDeliveryAddress(deliveryAddress);
        order.setStatus(status);
        order.setNotes(notes);
        order.setOrderDate(orderDate);
        order.setUpdatedAt(updatedAt);
        items.forEach(order::addItem);
        order.recalculateTotal();
        return order;
    }
}
