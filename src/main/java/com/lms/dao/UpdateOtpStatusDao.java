package com.lms.dao;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.lms.entity.PasswordResetToken;
import com.lms.entity.SendOtp;
import com.lms.entity.User;
import com.lms.repository.PasswordResetTokenRepository;
import com.lms.repository.SendOtpRepository;
import com.lms.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class UpdateOtpStatusDao {
	
	   @Autowired
	   SendOtpRepository otprepo;
	   
	   @Autowired
	   UserRepository userrepo;
	   
	     @Autowired
		 private  PasswordEncoder passwordEncoder;
	   
	     @Autowired
		 PasswordResetTokenRepository passresetrepo;
	    
	  
	   
	   public void UpdateOtpStatuDao(String id) {
		  log.info("UpdateOtpStatusDao called");
		   Optional<SendOtp> optional = otprepo.findById(id);
		  

		    if (optional.isPresent()) {
		        SendOtp entity = optional.get();
		        entity.setOtpStatus("D");
		        otprepo.save(entity);
		    }
		   
	   }
	   
	   public void Updatepassword(String id,String password,String ids) {
		   
		     
			  log.info("UpdatepasswordDao called");
			  System.out.println(password +"password");
			  String encryptedPassword = passwordEncoder.encode(password);
			 
			   Optional<User> optional = userrepo.findById(id);
			   Optional<PasswordResetToken> optiona = passresetrepo.findById(ids);
			  System.err.println(optiona +"success");
			    if (optional.isPresent()) {
			        User user = optional.get();
			        System.out.println(user +"user details");
			        user.setPassword(encryptedPassword);
			        userrepo.save(user);

				    
			       if(optiona.isPresent())
			       {
			    	   log.info("change password working");
			    	   PasswordResetToken pass=optiona.get();
			    	   System.err.println(pass);
			    	   pass.setUsed(true);
			    	   passresetrepo.save(pass);
			       }
			        
			        log.info("password updates successfully");
			    }
			   
		   }
	

}
