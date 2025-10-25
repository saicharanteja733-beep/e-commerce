package com.Mroads.ecommerce.Repository;



import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.Mroads.ecommerce.model.Products;

@Repository
public interface ProductRepository extends JpaRepository<Products, Long> {
    
    /**
     * Find products by category with pagination
     */
    Page<Products> findByCategory(String category, Pageable pageable);
    
    /**
     * Search products by name (case insensitive)
     */
    Page<Products> findByNameContainingIgnoreCase(String keyword, Pageable pageable);
    
    /**
     * Find low stock products
     */
    List<Products> findByStockQuantityLessThan(Integer threshold);
    
    /**
     * Find products by category without pagination
     */
    List<Products> findByCategory(String category);
    
    /**
     * Find products by price range
     */
    Page<Products> findByPriceBetween(BigDecimal  minPrice, BigDecimal  maxPrice, Pageable pageable);
    
    /**
     * Find products by category and price range
     */
    Page<Products> findByCategoryAndPriceBetween(String category, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
    
    /**
     * Get recently added products (for featured)
     */
    List<Products> findTop5ByOrderByCreatedAtDesc();
    
    /**
     * Get products with lowest stock (for bestsellers)
     */
    List<Products> findTop5ByOrderByStockQuantityAsc();
    
    /**
     * Count products with specific stock quantity
     */
    Long countByStockQuantity(Integer quantity);
    
    /**
     * Count products with stock less than threshold
     */
    Long countByStockQuantityLessThan(Integer threshold);
    List<Products> findByPriceLessThanEqual(Double price);
}