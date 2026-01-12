package com.lms.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.stereotype.Component;
import com.lms.entity.AddTrainer;
import com.lms.entity.SendOtp;
import com.lms.entity.User;
import com.lms.repository.AddTrainerRepository;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class AddTrainerDao {

	@Autowired
	AddTrainerRepository trainerrepo;
	
	@Autowired
	MongoOperations mongo;

	public AddTrainer addnewtarineer(AddTrainer trainer) {
		trainer.setStatus("A");
//		trainer.setTrainerid(System.currentTimeMillis());
		return trainerrepo.save(trainer);
	}
	public List<AddTrainer> findalltrainer() {
		return trainerrepo.findAll();
	}
	public AddTrainer finduserbyemail(String email) {
		AddTrainer traineemail = trainerrepo.findBypersonalemailid(email);
        log.info(email, traineemail);;
		if (traineemail != null) {
			return traineemail;
		}
		return null;

	}
	



}
