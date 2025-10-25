package com.Mroads.ecommerce.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "products")
@Data

public class Products {
	  @Id
	  @GeneratedValue(strategy = GenerationType.IDENTITY)
	  private Long id;
	  
	  @Column(nullable=false)
	  private String name;
	  
	  @Column(columnDefinition = "TEXT")
	   private String description;

	  @Column(nullable = false, precision = 10, scale = 2)
	  private BigDecimal price;
	  
	  @Column(name = "stock_quantity", nullable = false)
	  private Integer stockQuantity = 0;
	  private String category;

	  @Column(name = "image_url")
	  private String imageUrl;
	  
	  private LocalDateTime createdAt;
	  private LocalDateTime updatedAt;
	  @PrePersist
	    protected void onCreate() {
	        createdAt = LocalDateTime.now();
	        updatedAt = LocalDateTime.now();
	    }
	    
	    @PreUpdate
	    protected void onUpdate() {
	        updatedAt = LocalDateTime.now();
	    }


}
