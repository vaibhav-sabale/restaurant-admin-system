package com.restaurant.admin.repository;

import com.restaurant.admin.entity.Order;
import com.restaurant.admin.entity.OrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for customer orders and dashboard aggregations.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"items"})
    @Query("""
            SELECT DISTINCT o FROM Order o
            WHERE (:status IS NULL OR o.status = :status)
              AND (
                :search IS NULL OR
                LOWER(o.customerName) LIKE LOWER(CONCAT('%', :search, '%')) OR
                LOWER(o.orderCode) LIKE LOWER(CONCAT('%', :search, '%')) OR
                CAST(o.id AS string) LIKE CONCAT('%', :search, '%')
              )
            ORDER BY o.orderDate DESC, o.id DESC
            """)
    List<Order> findByFilters(
            @Param("status") OrderStatus status,
            @Param("search") String search
    );

    @EntityGraph(attributePaths = {"items"})
    List<Order> findByStatusOrderByOrderDateDescIdDesc(OrderStatus status);

    @Query("""
            SELECT DISTINCT o FROM Order o
            LEFT JOIN FETCH o.items i
            LEFT JOIN FETCH i.foodItem
            WHERE o.id = :id
            """)
    Optional<Order> findDetailedById(@Param("id") Long id);

    @Query("SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status")
    List<Object[]> countOrdersByStatus();

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status <> :cancelledStatus")
    BigDecimal sumActiveAndCompletedRevenue(@Param("cancelledStatus") OrderStatus cancelledStatus);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status = :deliveredStatus")
    BigDecimal sumRevenueByStatus(@Param("deliveredStatus") OrderStatus deliveredStatus);
}
