package com.Mroads.ecommerce.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Mroads.ecommerce.Repository.ProductRepository;
import com.Mroads.ecommerce.model.Products;

@Service
@Transactional
public class ProductService {

    @Autowired
    private ProductRepository productRepository;
    
    // ==================== CRUD OPERATIONS ====================
    
    /**
     * Create a new product
     */
    public Products createProduct(Products product) {
        return productRepository.save(product);
    }
    
    /**
     * Get all products with pagination
     */
    public Page<Products> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }
    
    /**
     * Get product by ID
     */
    public Optional<Products> getProductById(Long id) {
        return productRepository.findById(id);
    }
    
    /**
     * Update existing product
     */
    public Products updateProduct(Long id, Products productDetails) {
        Products product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        // Update all product fields
        product.setName(productDetails.getName());
        product.setDescription(productDetails.getDescription());
        product.setPrice(productDetails.getPrice());
        product.setCategory(productDetails.getCategory());
        product.setStockQuantity(productDetails.getStockQuantity());
        product.setImageUrl(productDetails.getImageUrl());
        
        return productRepository.save(product);
    }
    public List<Products> getProductsBelowPrice(double price) {
        return productRepository.findByPriceLessThanEqual(price);
    }
    
    /**
     * Delete product by ID
     */
    public void deleteProduct(Long id) {
        Products product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        productRepository.delete(product);
    }
    
    // ==================== SEARCH & FILTER OPERATIONS ====================
    
    /**
     * Get products by category with pagination
     */
    public Page<Products> getProductsByCategory(String category, Pageable pageable) {
        return productRepository.findByCategory(category, pageable);
    }
    
    /**
     * Search products by keyword (case insensitive)
     */
    public Page<Products> searchProducts(String keyword, Pageable pageable) {
        return productRepository.findByNameContainingIgnoreCase(keyword, pageable);
    }
    
    /**
     * Filter products by multiple criteria
     */
    public Page<Products> filterProducts(String category, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        // If all filters are provided
        if (category != null && minPrice != null && maxPrice != null) {
            return productRepository.findByCategoryAndPriceBetween(category, minPrice, maxPrice, pageable);
        } 
        // If only category is provided
        else if (category != null) {
            return productRepository.findByCategory(category, pageable);
        } 
        // If only price range is provided
        else if (minPrice != null && maxPrice != null) {
            return productRepository.findByPriceBetween(minPrice, maxPrice, pageable);
        } 
        // No filters - return all products
        else {
            return productRepository.findAll(pageable);
        }
    }
    
    /**
     * Get products by price range
     */
    public Page<Products> getProductsByPriceRange(BigDecimal  minPrice, BigDecimal maxPrice , Pageable pageable) {
        if (minPrice == null || maxPrice == null) {
            throw new RuntimeException("Both minPrice and maxPrice are required");
        }
        return productRepository.findByPriceBetween(minPrice, maxPrice, pageable);
    }
    
    // ==================== STOCK MANAGEMENT ====================
    
    /**
     * Update product stock quantity
     */
    public Products updateStock(Long id, Integer quantity) {
        Products product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        // Check if stock will go negative
        if (product.getStockQuantity() + quantity < 0) {
            throw new RuntimeException("Insufficient stock");
        }
        
        product.setStockQuantity(product.getStockQuantity() + quantity);
        return productRepository.save(product);
    }
    
    /**
     * Check if product has sufficient stock
     */
    public boolean isProductInStock(Long productId, Integer quantity) {
        Optional<Products> product = productRepository.findById(productId);
        return product.isPresent() && product.get().getStockQuantity() >= quantity;
    }
    
    /**
     * Decrease product stock (for orders)
     */
    public void decreaseStock(Long productId, Integer quantity) {
        Products product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock for product: " + product.getName());
        }
        
        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);
    }
    
    /**
     * Increase product stock (for restocking)
     */
    public void increaseStock(Long productId, Integer quantity) {
        Products product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setStockQuantity(product.getStockQuantity() + quantity);
        productRepository.save(product);
    }
    
    // ==================== ANALYTICS & REPORTS ====================
    
    /**
     * Get low stock products (below threshold)
     */
    public List<Products> getLowStockProducts(Integer threshold) {
        return productRepository.findByStockQuantityLessThan(threshold);
    }
    
    /**
     * Get product statistics
     */
    public Map<String, Object> getProductStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // Total products count
        Long totalProducts = productRepository.count();
        
        // Out of stock products (stock = 0)
        Long outOfStock = productRepository.countByStockQuantity(0);
        
        // Low stock products (stock < 10)
        Long lowStock = productRepository.countByStockQuantityLessThan(10);
        
        // Calculate average price
        BigDecimal averagePrice = productRepository.findAll().stream()
                .map(Products::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(totalProducts), 2, RoundingMode.HALF_UP);
        
        // Populate statistics
        stats.put("totalProducts", totalProducts);
        stats.put("outOfStock", outOfStock);
        stats.put("lowStock", lowStock);
        stats.put("averagePrice", averagePrice);
        stats.put("inStock", totalProducts - outOfStock);
        
        return stats;
    }
    
    /**
     * Get products count by category
     */
    public Map<String, Long> getProductsCountByCategory() {
        List<Products> allProducts = productRepository.findAll();
        return allProducts.stream()
                .collect(Collectors.groupingBy(
                    Products::getCategory, 
                    Collectors.counting()
                ));
    }
    
    // ==================== BULK OPERATIONS ====================
    
    /**
     * Create multiple products at once
     */
    public List<Products> createBulkProducts(List<Products> products) {
        return productRepository.saveAll(products);
    }
    
    /**
     * Update stock for multiple products
     */
    @Transactional
    public void updateBulkStock(Map<Long, Integer> stockUpdates) {
        for (Map.Entry<Long, Integer> entry : stockUpdates.entrySet()) {
            updateStock(entry.getKey(), entry.getValue());
        }
    }
    
    /**
     * Delete multiple products
     */
    @Transactional
    public void deleteBulkProducts(List<Long> productIds) {
        for (Long id : productIds) {
            deleteProduct(id);
        }
    }
    
    // ==================== FEATURED PRODUCTS ====================
    
    /**
     * Get featured products (custom logic - recently added)
     */
    public List<Products> getFeaturedProducts() {
        // Return recently added products
        return productRepository.findTop5ByOrderByCreatedAtDesc();
    }
    
    /**
     * Get best-selling products (custom logic - low stock indicates sales)
     */
    public List<Products> getBestSellingProducts() {
        // Return products with low stock (indicating they're selling well)
        return productRepository.findTop5ByOrderByStockQuantityAsc();
    }
    
    /**
     * Get products by category without pagination
     */
    public List<Products> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }
}