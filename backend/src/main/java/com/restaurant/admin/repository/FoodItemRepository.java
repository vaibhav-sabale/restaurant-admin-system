package com.restaurant.admin.repository;

import com.restaurant.admin.entity.FoodItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA repository for menu food items.
 */
public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {

    List<FoodItem> findByAvailableTrueOrderByCategoryAscNameAsc();
}
