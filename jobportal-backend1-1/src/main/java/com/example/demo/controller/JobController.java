package com.example.demo.controller;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.demo.model.Job;
import com.example.demo.model.User;
import com.example.demo.repository.JobRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.JobService;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;

    public JobController(JobService jobService,UserRepository userRepository,JobRepository jobRepository) {
        this.jobService = jobService;
        this.userRepository= userRepository;
        this.jobRepository= jobRepository;
    }

    // 1. Get all jobs
    @GetMapping
    public ResponseEntity<List<Job>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    // 2. Get job by ID
    @GetMapping("/{id}")
    public ResponseEntity<Job> getJobById(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    // 3. Create job
    @PostMapping
    public ResponseEntity<Job> createJob(@RequestBody Job job) {

        Long userId = job.getCreatedById();   // 👈 frontend-la irundhu varum

        if (userId == null) {
            return ResponseEntity.badRequest().build();
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        job.setCreatedBy(user);                 // 👈 User set
        job.setCreatedAt(LocalDateTime.now());  // 👈 time set

        return ResponseEntity.ok(jobRepository.save(job));
    }



    // 4. Update job
    @PutMapping("/{id}")
    public ResponseEntity<Job> updateJob(@PathVariable Long id, @RequestBody Job job) {
        return ResponseEntity.ok(jobService.updateJob(id, job));
    }

    // 5. Delete job
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteJob(@PathVariable Long id) {
        jobService.deleteJob(id);
        return ResponseEntity.ok("Job deleted");
    }

    // 6. Search jobs
    @GetMapping("/search")
    public ResponseEntity<List<Job>> searchJobs(@RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(jobService.searchJobs(keyword));
    }

    // 7. Get latest jobs
    @GetMapping("/latest")
    public ResponseEntity<List<Job>> getLatestJobs() {
        return ResponseEntity.ok(jobService.getLatestJobs());
    }
}