package com.lms.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.lms.config.ResponseStructure;
import com.lms.dao.BatchDao;
import com.lms.dto.AddCourseDto;
import com.lms.dto.BatchDto;
import com.lms.entity.AddCourse;
import com.lms.entity.Batch;
import com.lms.entity.Questions;
import com.lms.exceptions.CourseIdnotFoundException;
import com.lms.exceptions.UserAlreadyExistsException;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class BatchService {
	
	
	@Autowired
	BatchDao batchdao;
	
	public ResponseEntity<ResponseStructure<List<Batch>>> savebatch(Batch batch) {
		log.info("batch"+batch);
		Batch batc=batchdao.savebatchsedetails(batch);
		if (batc!= null) {
	         
	         ResponseStructure<List<Questions>>responseStructure= new ResponseStructure<>();
			responseStructure.setMessage("Batch created successfully");
			responseStructure.setStatus(HttpStatus.CREATED.value());
			responseStructure.setData(batc);
			
			return new ResponseEntity<ResponseStructure<List<Batch>>>(HttpStatus.OK);
		} else {
			throw new UserAlreadyExistsException("batch can not be empty");
		}
	}
	
	
	public ResponseEntity<ResponseStructure<List<Batch>>> findallthebatch() {
		List<Batch> batch = batchdao.findallbatch();
		List<BatchDto> batchdto = new ArrayList<>();
		if (batch != null && !batch.isEmpty()) {
			for (Batch b : batch) {
				System.err.println(b.getCourseid());
				BatchDto batdto = new 	BatchDto();
				 batdto.setBatchid(b.getBatchid());
				  batdto.setBatchno(b.getBatchno());
				  batdto.setCourseid(b.getCourseid());
				  batdto.setEnddate(b.getEnddate());
				  batdto.setStartdate(b.getStartdate());
				  batdto.setStudentcapacity(b.getStudentcapacity());
				  batdto.setTrainingmode(b.getTrainingmode());
				  batchdto.add(batdto);

			}

			ResponseStructure<List<Batch>> structure = new ResponseStructure<>();
			structure.setData(batchdto);
			structure.setMessage("Batch founded");
			structure.setStatus(HttpStatus.OK.value());
			return new ResponseEntity<ResponseStructure<List<Batch>>>(structure, HttpStatus.OK);
		} else {
			throw new CourseIdnotFoundException("Batch not found");
		}

	}


}
