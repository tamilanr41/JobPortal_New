//package com.example.demo.service;
//
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Service;
//
//import com.example.demo.model.Application;
//import com.example.demo.model.User;
//import com.example.demo.repository.ApplicationRepository;
//import com.example.demo.repository.JobRepository;
//import com.example.demo.repository.UserRepository;
//
//@Service
//public class DashboardService {
//
//    private final UserRepository userRepo;
//    private final JobRepository jobRepo;
//    private final ApplicationRepository appRepo;
//
//    public DashboardService(
//            UserRepository userRepo,
//            JobRepository jobRepo,
//            ApplicationRepository appRepo) {
//        this.userRepo = userRepo;
//        this.jobRepo = jobRepo;
//        this.appRepo = appRepo;
//    }
//
//    // 🔹 1. Get my dashboard stats
//    public Map<String, Object> getMyDashboardStats() {
//        String email = SecurityContextHolder.getContext().getAuthentication().getName();
//        User user = userRepo.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        Map<String, Object> stats = new HashMap<>();
//
//        if (user.getRole().equals("ROLE_JOB_SEEKER")) {
//            // Job seeker stats
//            List<Application> totalApps = appRepo.findByUserId(user.getId());
//            long pendingApps = appRepo.countByUserIdAndStatus(user.getId(), "PENDING");
//            long approvedApps = appRepo.countByUserIdAndStatus(user.getId(), "APPROVED");
//
//            stats.put("totalApplications", totalApps);
//            stats.put("pendingApplications", pendingApps);
//            stats.put("approvedApplications", approvedApps);
//            stats.put("profileCompletion", user.getProfileCompletion());
//
//        } else if (user.getRole().equals("ROLE_EMPLOYEE")) {
//            // Employer stats
//            long myJobs = jobRepo.countByCreatedById(user.getId());
//            long totalApplicants = appRepo.countByEmployerId(user.getId());
//
//            stats.put("myJobs", myJobs);
//            stats.put("totalApplicants", totalApplicants);
//
//        } else if (user.getRole().equals("ROLE_ADMIN")) {
//            // Admin stats
//            stats.put("totalUsers", userRepo.count());
//            stats.put("totalJobs", jobRepo.count());
//            stats.put("totalApplications", appRepo.count());
//        }
//
//        return stats;
//    }
//
//    // 🔹 2. Get platform stats
//    public Map<String, Object> getPlatformStats() {
//        Map<String, Object> stats = new HashMap<>();
//        
//        stats.put("totalJobs", jobRepo.count());
//        stats.put("totalUsers", userRepo.count());
//        stats.put("totalApplications", appRepo.count());
//        
//        return stats;
//    }
//}