package com.lms.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.lms.entity.Batch;

@Repository
public interface BatchRepository extends MongoRepository<Batch, String> {

}
