package com.Mroads.ecommerce.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import lombok.Data;

@Entity
@Table(name="users")
@Data
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	 @Column(unique = true, nullable = false)
	   private String username; 
	
	
	
	@Column(unique=true ,nullable=false)
	private String email;
	
	@Column(nullable = false)
    private String password;
	
	 @Enumerated(EnumType.STRING)
	 @Column(nullable = false)
	 private Role role = Role.USER; 
	 
	
	 private LocalDateTime createdAt;
	 private LocalDateTime updatedAt;
	 
	 @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
	 private UserProfile userProfile;
	 
	 @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
	    private List<Order> orders = new ArrayList<>();
	 
	 @PrePersist
      protected void onCreate() {
	        createdAt = LocalDateTime.now();
	        updatedAt = LocalDateTime.now();
	    }
	    
	    @PreUpdate
	    protected void onUpdate() {
	        updatedAt = LocalDateTime.now();
	    }
	    
	    public enum Role {
	        USER, ADMIN
	        

}
}
