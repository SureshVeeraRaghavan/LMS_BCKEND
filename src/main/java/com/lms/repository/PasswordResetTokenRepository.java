package com.lms.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import com.lms.entity.PasswordResetToken;


@Repository
public interface PasswordResetTokenRepository extends MongoRepository<PasswordResetToken, String> {
	@Query("{ 'email': ?0, 'used': false }")
	public PasswordResetToken email(String email);
}
