package com.lms.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.lms.entity.Certificate;

@Repository
public interface CertificateRepository extends MongoRepository<Certificate, String>{
	
	
	List<Certificate> findByuserid(String userid);

}
