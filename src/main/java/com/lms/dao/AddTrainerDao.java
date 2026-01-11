package com.lms.dao;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.lms.entity.AddTrainer;
import com.lms.repository.AddTrainerRepository;

@Component
public class AddTrainerDao {

	@Autowired
	AddTrainerRepository trainerrepo;

	public AddTrainer addnewtarineer(AddTrainer trainer) {
//		trainer.setTrainerid(System.currentTimeMillis());
		return trainerrepo.save(trainer);
	}
	public List<AddTrainer> findalltrainer() {
		return trainerrepo.findAll();
	}

}
