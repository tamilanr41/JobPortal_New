// ApplicationController.java
package com.example.demo.controller;

import com.example.demo.model.Application;
import com.example.demo.model.Job;
import com.example.demo.model.User;
import com.example.demo.repository.ApplicationRepository;
import com.example.demo.repository.JobRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin("*")
public class ApplicationController {
    
    @Autowired
    private ApplicationRepository applicationRepository;
    
    @Autowired
    private JobRepository jobRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    private final String UPLOAD_DIR = "uploads/";
    
    // Get all applications
    @GetMapping
    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }
    
    // Get application by ID
    @GetMapping("/{id}")
    public ResponseEntity<Application> getApplicationById(@PathVariable Long id) {
        Optional<Application> application = applicationRepository.findById(id);
        return application.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    // Get applications by user ID (for job seekers)
    @GetMapping("/user/{userId}")
    public List<Application> getApplicationsByUser(@PathVariable Long userId) {
        return applicationRepository.findByUserId(userId);
    }
    
    // Get applications by employer ID (for employers)
    @GetMapping("/employer/{employerId}")
    public List<Application> getApplicationsByEmployer(@PathVariable Long employerId) {
        // Get all jobs created by this employer
        List<Job> employerJobs = jobRepository.findByCreatedBy_Id(employerId);
        List<Long> jobIds = employerJobs.stream()
                .map(Job::getId)
                .toList();
        
        // Get applications for those jobs
        return applicationRepository.findByJobIdIn(jobIds);
    }
    
    // Check if user already applied to a job
    @GetMapping("/check")
    public Map<String, Boolean> checkApplication(
            @RequestParam Long userId,
            @RequestParam Long jobId) {
        
        boolean exists = applicationRepository.existsByUserIdAndJobId(userId, jobId);
        Map<String, Boolean> response = new HashMap<>();
        response.put("applied", exists);
        return response;
    }
    
    // Create new application (with file upload)
    @PostMapping("/apply")
    public ResponseEntity<?> createApplication(
            @RequestParam("name") String name,
            @RequestParam("skills") String skills,
            @RequestParam("resume") MultipartFile resume,
            @RequestParam("userId") Long userId,
            @RequestParam("jobId") Long jobId) {
        
        try {
            // Check if already applied
            if (applicationRepository.existsByUserIdAndJobId(userId, jobId)) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "You have already applied for this job");
                return ResponseEntity.badRequest().body(error);
            }
            
            // Find job and user
            Optional<Job> jobOpt = jobRepository.findById(jobId);
            Optional<User> userOpt = userRepository.findById(userId);
            
            if (jobOpt.isEmpty() || userOpt.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Job or User not found");
                return ResponseEntity.badRequest().body(error);
            }
            
            Job job = jobOpt.get();
            User user = userOpt.get();
            
            // Save resume file
            String resumeFileName = saveFile(resume);
            
            // Create application
            Application application = new Application();
            application.setJob(job);
            application.setUser(user);
            application.setName(name);
            application.setEmail(user.getEmail());
            application.setSkills(skills);
            application.setResume(resumeFileName);
            application.setStatus("PENDING");
            application.setAppliedDate(LocalDateTime.now());
            
            Application savedApplication = applicationRepository.save(application);
            
            return ResponseEntity.ok(savedApplication);
            
        } catch (IOException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to upload resume: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to create application: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
    
    // Update application status
    @PutMapping("/{id}/status")
    public ResponseEntity<Application> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusUpdate) {
        
        Optional<Application> applicationOpt = applicationRepository.findById(id);
        if (applicationOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Application application = applicationOpt.get();
        application.setStatus(statusUpdate.get("status"));
        Application updatedApplication = applicationRepository.save(application);
        
        return ResponseEntity.ok(updatedApplication);
    }
    
    // Delete application
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteApplication(@PathVariable Long id) {
        if (!applicationRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        
        applicationRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
    
    // Helper method to save file
    private String saveFile(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("File is empty");
        }
        
        // Create uploads directory if it doesn't exist
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // Generate unique filename
        String originalFileName = file.getOriginalFilename();
        String fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
        String fileName = System.currentTimeMillis() + "_" + 
                         originalFileName.replaceAll("[^a-zA-Z0-9.-]", "_");
        
        // Save file
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath);
        
        return fileName;
    }
}