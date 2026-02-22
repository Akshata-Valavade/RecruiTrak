package com.arrow.gc.recruitrak.service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import com.arrow.gc.recruitrak.entity.ArtJobRequestEntity;
import com.arrow.gc.recruitrak.model.ArtJobRequest;
import com.arrow.gc.recruitrak.model.Attachments;
import com.arrow.gc.recruitrak.model.JobRequestSummary;

public interface ArtJobRequestService {

	Long save(ArtJobRequest artJobRequest, MultipartFile jobDescriptionFile, String globalId);

	
	Map<String, Object> getJobRequestsByGlobalId(String globalId, int pageSize, int pageNumber);

	Optional<ArtJobRequestEntity> updateStatus(Long requestId, String status,String globalId);



	Map<String, Object> getAllJobRequests(int pageSize, int pageNumber);


	Attachments downloadAttachment(Long requestId) throws FileNotFoundException, IOException, NoSuchAlgorithmException;


	Optional<Map<String, Object>> getJobRequestById(Long requestId);


	boolean updateJobRequest(Long requestId, ArtJobRequest updatedJobRequest, MultipartFile jobDescriptionFile,
			String globalId);


	List<Map<String, Object>> getDepartmentsOrderedByJobRequests();


	Page<JobRequestSummary> getJobRequestSummaryByDepartment(Long departmentId, int pageNumber, int pageSize);


	Page<JobRequestSummary> searchJobRequests(String query, int pageNumber, int pageSize);


	Map<String, Object> searchJobRequestsInDashboard(String query, int pageNumber, int pageSize, String globalId);

    
}
