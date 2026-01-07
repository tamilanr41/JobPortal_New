package com.example.demo.repository; 
import java.util.List; 
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.Job; 
public interface JobRepository extends JpaRepository<Job, Long> { 
	// Simple search by title 
	List<Job> findByTitleContainingIgnoreCase(String title); 
	// Get latest jobs 
	List<Job> findTop10ByOrderByIdDesc();
	// Get jobs by company
	List<Job> findByCompanyContainingIgnoreCase(String company);
	// Get jobs by location 
	List<Job> findByLocationContainingIgnoreCase(String location);
	
	List<Job> findByCreatedBy_Id(Long employerId);
	
}