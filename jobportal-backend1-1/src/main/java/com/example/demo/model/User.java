package com.example.demo.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name = "users") 
public class User {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id; @Column(nullable = false)
	private String name; 
	@Column(nullable = false, unique = true)
	private String email; 
	@Column(nullable = false)
	private String password; 
	@Column(nullable = false)
	private String role; 
	// ROLE_ADMIN, ROLE_EMPLOYEE, ROLE_JOB_SEEKER 
	private String location; 
	private String skills; 
	private String bio;
	private String phone;
	@Column(name = "created_at") 
	private LocalDateTime createdAt;
	@Column(name = "updated_at")
	private LocalDateTime updatedAt; 
	// Getters and Setters
	public Long getId() { return id; } 
	public void setId(Long id) { this.id = id; }
	public String getName() { return name; } 
	public void setName(String name) { this.name = name; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; } 
	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
	public String getRole() { return role; }
	public void setRole(String role) { this.role = role; }
	public String getLocation() { return location; } 
	public void setLocation(String location) { this.location = location; }
	public String getSkills() { return skills; } public void setSkills(String skills) 
	{ this.skills = skills; } public String getBio() { return bio; }
	public void setBio(String bio) { this.bio = bio; }
	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public LocalDateTime getUpdatedAt() { return updatedAt; }
	// Pre-persist and pre-update
	@PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }
	@PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); } }
