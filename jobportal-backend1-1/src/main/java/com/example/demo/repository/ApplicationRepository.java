// ApplicationRepository.java
package com.example.demo.repository;

import com.example.demo.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    
    // Find applications by job ID
    List<Application> findByJobId(Long jobId);
    
    // Find applications by user ID
    List<Application> findByUserId(Long userId);
    
    // Find applications by job IDs (for employer)
    List<Application> findByJobIdIn(List<Long> jobIds);
    
    // Check if user already applied to a job
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Application a WHERE a.user.id = :userId AND a.job.id = :jobId")
    boolean existsByUserIdAndJobId(@Param("userId") Long userId, @Param("jobId") Long jobId);
    
    // Find application by user and job
    Optional<Application> findByUserIdAndJobId(Long userId, Long jobId);
    
    // Count applications by status
    long countByStatus(String status);
}