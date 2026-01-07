package com.example.demo.service;

import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;

@Service
@Transactional
public class UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    // ✅ Constructor injection
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        logger.info("UserService initialized with UserRepository and PasswordEncoder");
    }
    
    // 🔹 CREATE USER (Registration)
    public User createUser(User user) {
        logger.info("Creating user with email: {}", user.getEmail());
        
        // 1. Check email exists
        Optional<User> existingUser = userRepository.findByEmail(user.getEmail());
        if (existingUser.isPresent()) {
            throw new RuntimeException("Email already registered: " + user.getEmail());
        }
        
        // 2. Encode password
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);
        logger.info("Password encoded");
        
        // 3. Set default role
        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("ROLE_JOB_SEEKER");
        }
        
        // 4. Ensure ROLE_ prefix
        String role = user.getRole();
        if (!role.startsWith("ROLE_")) {
            user.setRole("ROLE_" + role);
        }
        logger.info("Final role: {}", user.getRole());
        
        // 5. Save user
        User savedUser = userRepository.save(user);
        logger.info("User saved with ID: {}", savedUser.getId());
        
        return savedUser;
    }
    
    // 🔹 SAVE USER (Alternative method)
    public User saveUser(User user) {
        return createUser(user); // Reuse createUser logic
    }
    
    // 🔹 GET ALL USERS
    public List<User> getAllUsers() {
        logger.info("Getting all users");
        return userRepository.findAll();
    }
    
    // 🔹 GET USER BY ID
    public User getUserById(Long id) {
        logger.info("Getting user by ID: {}", id);
        return userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("User not found with ID: {}", id);
                    return new RuntimeException("User not found with id: " + id);
                });
    }
    
    // 🔹 UPDATE USER
    public User updateUser(Long id, User userDetails) {
        logger.info("Updating user ID: {}", id);
        User user = getUserById(id);
        
        // Update fields if provided
        if (userDetails.getName() != null) {
            user.setName(userDetails.getName());
        }
        if (userDetails.getEmail() != null && !userDetails.getEmail().equals(user.getEmail())) {
            // Check new email doesn't exist
            if (userRepository.findByEmail(userDetails.getEmail()).isPresent()) {
                throw new RuntimeException("Email already exists: " + userDetails.getEmail());
            }
            user.setEmail(userDetails.getEmail());
        }
        if (userDetails.getLocation() != null) user.setLocation(userDetails.getLocation());
        if (userDetails.getSkills() != null) user.setSkills(userDetails.getSkills());
        if (userDetails.getBio() != null) user.setBio(userDetails.getBio());
        if (userDetails.getPhone() != null) user.setPhone(userDetails.getPhone());
        if (userDetails.getRole() != null) user.setRole(userDetails.getRole());
        
        // Update password if provided
        if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDetails.getPassword()));
        }
        
        User updatedUser = userRepository.save(user);
        logger.info("User updated: {}", updatedUser);
        return updatedUser;
    }
    
    // 🔹 DELETE USER
    public void deleteUser(Long id) {
        logger.info("Deleting user ID: {}", id);
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
        logger.info("User deleted successfully");
    }
    
    // 🔹 SEARCH USERS
    public List<User> searchUsers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllUsers();
        }
        logger.info("Searching users with keyword: {}", keyword);
        return userRepository.findByNameContainingIgnoreCase(keyword);
    }
    
    // 🔹 GET USERS BY ROLE
    public List<User> getUsersByRole(String role) {
        String formattedRole = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        logger.info("Getting users by role: {}", formattedRole);
        return userRepository.findByRole(formattedRole);
    }
    
    // 🔹 FIND BY EMAIL (for login)
    public User findByEmail(String email) {
        logger.info("Finding user by email: {}", email);
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }
    
    // 🔹 CHECK IF EMAIL EXISTS
    public boolean emailExists(String email) {
        return userRepository.findByEmail(email).isPresent();
    }
    
    // 🔹 COUNT USERS
    public long countUsers() {
        long count = userRepository.count();
        logger.info("Total users in database: {}", count);
        return count;
    }
}