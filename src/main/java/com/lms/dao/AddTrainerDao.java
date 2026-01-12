package com.lms.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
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
	
	public AddTrainer deactivethetrainer(String id) {
		log.info( id +"trainer id");
		  AddTrainer trainer = trainerrepo.findByTrainerid(id);
		  System.out.println(trainer);

		    if (trainer!=null) {
		    	
		       trainer.setStatus("D");
		       return trainerrepo.save(trainer);
		    }
			return null;
			
		
	}

}
