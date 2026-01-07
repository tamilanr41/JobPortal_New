package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.model.Application;
import com.example.demo.model.Job;
import com.example.demo.model.User;
import com.example.demo.repository.ApplicationRepository;
import com.example.demo.repository.JobRepository;
import com.example.demo.repository.UserRepository;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;


@Service
public class ApplicationService {

    private final ApplicationRepository appRepo;
    private final UserRepository userRepo;
    private final JobRepository jobRepo;

    public ApplicationService(ApplicationRepository appRepo, UserRepository userRepo, JobRepository jobRepo) {
        this.appRepo = appRepo;
        this.userRepo = userRepo;
        this.jobRepo = jobRepo;
    }

    // 🔹 1. Apply for a job
    public Application createApplication(
            Long userId,
            Long jobId,
            String name,
            String skills,
            MultipartFile resumeFile) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Job job = jobRepo.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        Application app = new Application();
        app.setUser(user);                 // ✅ FIX
        app.setJob(job);                   // ✅ FIX

        app.setName(name);
        app.setEmail(user.getEmail());     // ✅ auto fill
        app.setPhone(user.getPhone());     // ✅ auto fill if exists
        app.setSkills(skills);

        app.setStatus("PENDING");
        app.setAppliedDate(LocalDateTime.now());

        if (resumeFile != null && !resumeFile.isEmpty()) {
            String filename = storeResume(resumeFile);
            app.setResume(filename);
        }

        return appRepo.save(app);
    }


    

    private String storeResume(MultipartFile file) {
        try {
            String uploadDir = "uploads/resumes/";

            // folder illa na create pannum
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, filename);

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return filename; // DB la store panna
        } catch (Exception e) {
            throw new RuntimeException("Resume upload failed");
        }
    }

	// 🔹 2. Get all applications by a user
    public List<Application> getMyApplications(Long userId) {
        return appRepo.findByUserId(userId);
    }

    // 🔹 3. Get applications for a job
    public List<Application> getApplicationsByJob(Long jobId) {
        return appRepo.findByJobId(jobId);
    }

    // 🔹 4. Update application status
    public Application updateStatus(Long appId, String status) {
        Application app = appRepo.findById(appId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        app.setStatus(status);
        return appRepo.save(app);
    }

    // 🔹 5. Delete application
    public void deleteApplication(Long id) {
        appRepo.deleteById(id);
    }

    // 🔹 6. Check if user applied for a job
    public boolean checkIfApplied(Long userId, Long jobId) {
        return appRepo.existsByUserIdAndJobId(userId, jobId);
    }

    // 🔹 7. Get application by ID
    public Application getApplicationById(Long id) {
        return appRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));
    }

    // 🔹 8. Get all applications for jobs created by an employer
    public List<Application> getApplicationsByEmployerId(Long employerId) {
        List<Job> jobs = jobRepo.findByCreatedBy_Id(employerId);

        List<Application> applications = new ArrayList<>();
        for (Job job : jobs) {
            applications.addAll(appRepo.findByJobId(job.getId()));
        }

        return applications;
    }
}
