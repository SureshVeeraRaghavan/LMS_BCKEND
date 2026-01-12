package com.lms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import com.lms.entity.AddTrainer;
;


@Repository
public interface AddTrainerRepository  extends MongoRepository<AddTrainer,String>{
	
	@Query(value = "{ 'trainerid' : ?0 }", exists = true)
	boolean existsByTrainerid(String trainerid);

	 public AddTrainer findBypersonalemailid(String email);
	 
	 Optional<AddTrainer> findByTrainerid(String trainerid);
}
