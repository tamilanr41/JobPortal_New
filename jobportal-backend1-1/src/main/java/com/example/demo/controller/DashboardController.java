//package com.example.demo.controller;
//
//import java.util.Map;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import com.example.demo.service.DashboardService;
//
//@RestController
//@RequestMapping("/api/dashboard")
//public class DashboardController {
//
//    private final DashboardService dashboardService;
//
//    public DashboardController(DashboardService dashboardService) {
//        this.dashboardService = dashboardService;
//    }
//
//    // 🔹 1. Get my dashboard stats
//    @GetMapping("/my-stats")
//    public ResponseEntity<Map<String, Object>> getMyStats() {
//        Map<String, Object> stats = dashboardService.getMyDashboardStats();
//        return ResponseEntity.ok(stats);
//    }
//
//    // 🔹 2. Get platform overview (public)
//    @GetMapping
//    public ResponseEntity<Map<String, Object>> getPlatformStats() {
//        Map<String, Object> stats = dashboardService.getPlatformStats();
//        return ResponseEntity.ok(stats);
//    }
//}