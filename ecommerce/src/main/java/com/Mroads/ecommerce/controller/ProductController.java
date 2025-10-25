package com.Mroads.ecommerce.controller;


import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.Mroads.ecommerce.model.Products;
import com.Mroads.ecommerce.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;
    
    // ==================== PUBLIC ENDPOINTS ====================
    
    /**
     * Get all products with pagination and sorting
     */
    @GetMapping
    public Page<Products> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return productService.getAllProducts(pageable);
    }
    
    /**
     * Get product by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Products> getProductById(@PathVariable Long id) {
        Optional<Products> product = productService.getProductById(id);
        return product.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Get products by category with pagination
     */
    @GetMapping("/category/{category}")
    public Page<Products> getProductsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return productService.getProductsByCategory(category, pageable);
    }
    
    /**
     * Search products by keyword
     */
    @GetMapping("/search")
    public Page<Products> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return productService.searchProducts(keyword, pageable);
    }
    @GetMapping("/price/max")
    public List<Products> getProductsBelowPrice(@RequestParam double price) {
        return productService.getProductsBelowPrice(price);
    }
   

    
    /**
     * Get low stock products (requires authentication)
     */
    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<Products> getLowStockProducts(@RequestParam(defaultValue = "10") Integer threshold) {
        return productService.getLowStockProducts(threshold);
    }
    
    // ==================== ADMIN ENDPOINTS ====================
    
    /**
     * Create a new product (Admin only)
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")

    public Products createProduct(@RequestBody Products product) {
        return productService.createProduct(product);
    }
    
    /**
     * Create multiple products at once (Admin only)
     */
    @PostMapping("/bulk")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Products> createBulkProducts(@RequestBody List<Products> products) {
        return productService.createBulkProducts(products);
    }
    
    /**
     * Update existing product (Admin only)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Products updateProduct(@PathVariable Long id, @RequestBody Products product) {
        return productService.updateProduct(id, product);
    }
    
    /**
     * Update product stock quantity (Admin only)
     */
    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public Products updateStock(@PathVariable Long id, @RequestParam Integer quantity) {
        return productService.updateStock(id, quantity);
    }
    
    /**
     * Update stock for multiple products (Admin only)
     */
    @PatchMapping("/bulk/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateBulkStock(@RequestBody Map<Long, Integer> stockUpdates) {
        productService.updateBulkStock(stockUpdates);
        return ResponseEntity.ok().build();
    }
    
    /**
     * Delete product by ID (Admin only)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok().build();
    }
    
    /**
     * Delete multiple products (Admin only)
     */
    @DeleteMapping("/bulk")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteBulkProducts(@RequestBody List<Long> productIds) {
        productService.deleteBulkProducts(productIds);
        return ResponseEntity.ok().build();
    }
}