package com.lms.dao;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.lms.entity.AddCourse;
import com.lms.entity.Batch;
import com.lms.repository.BatchRepository;

@Component
public class BatchDao {
	
	@Autowired
	BatchRepository batchrepo;
	
	public Batch savebatchsedetails(Batch batch) {
		batch.setBatchid(System.currentTimeMillis());
		return batchrepo.save(batch);

	}
	public List<Batch> findallbatch() {
		return batchrepo.findAll();
	}

}
