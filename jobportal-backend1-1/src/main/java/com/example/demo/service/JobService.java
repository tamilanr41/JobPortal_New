package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import com.example.demo.model.Job;
import com.example.demo.repository.JobRepository;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    // 1. Get all jobs
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    // 2. Get job by ID
    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
    }

    // 3. Save job
    public Job saveJob(Job job) {
        job.setCreatedAt(LocalDateTime.now());
        return jobRepository.save(job);
    }

    // 4. Update job
    public Job updateJob(Long id, Job jobDetails) {
        Job job = getJobById(id);
        
        if (jobDetails.getTitle() != null) job.setTitle(jobDetails.getTitle());
        if (jobDetails.getCompany() != null) job.setCompany(jobDetails.getCompany());
        if (jobDetails.getLocation() != null) job.setLocation(jobDetails.getLocation());
        if (jobDetails.getDescription() != null) job.setDescription(jobDetails.getDescription());
        if (jobDetails.getSalary() != null) job.setSalary(jobDetails.getSalary());
        if (jobDetails.getJobType() != null) job.setJobType(jobDetails.getJobType());
        
        return jobRepository.save(job);
    }

    // 5. Delete job
    public void deleteJob(Long id) {
        jobRepository.deleteById(id);
    }

    // 6. Search jobs
    public List<Job> searchJobs(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllJobs();
        }
        return jobRepository.findByTitleContainingIgnoreCase(keyword);
    }

    // 7. Get latest jobs
    public List<Job> getLatestJobs() {
        return jobRepository.findTop10ByOrderByIdDesc();
    }
}