package com.lms.service;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.lms.config.ResponseStructure;
import com.lms.dao.UserDao;
import com.lms.dto.UserDto;
import com.lms.dto.UsersDto;
import com.lms.dto.LoginResponseDto;
import com.lms.dto.TrainerLoginResponseDto;
import com.lms.entity.AddTrainer;
import com.lms.entity.User;

import com.lms.exceptions.UserAlreadyExistsException;
import com.lms.repository.AddTrainerRepository;
import com.lms.exceptions.InvalidLoginException;
import com.lms.utils.jwtutil;

import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserService {

	@Autowired
	private JavaMailSender javamailsender;

	@Autowired
	UserDao userdao;

	@Autowired
	UserDto userdto;

	@Autowired
	UsersDto usersdto;
	@Autowired
	private jwtutil jwt;
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	AddTrainerRepository trainerrepo;

	public ResponseEntity<ResponseStructure<User>> saveuser(User user) {
		User useremail = userdao.finduserbyemail(user.getEmail());
		if (useremail == null) {
			user = userdao.saveuser(user);
			usersdto.setFirstname(user.getFirstname());
			usersdto.setLastname(user.getLastname());
			usersdto.setPassword(user.getPassword());
			usersdto.setEmail(user.getEmail());
			usersdto.setRole(user.getRole());
			usersdto.setStatus(user.getStatus());
			usersdto.setCompanyId(user.getCompanyId());
			usersdto.setId(user.getId());
			try {
				MimeMessage mimeMessage = javamailsender.createMimeMessage();
				MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

				helper.setFrom("LMS <no-reply@accounts.google.com>");
				helper.setTo(user.getEmail());
				helper.setSubject("User Registration Mail");

				String body = String.format(
						"""
						    <!DOCTYPE html>
								<html>
								<body style="font-family:'Poppins', sans-serif; background-color:#f4f4f4; padding:20px;">
								  <div style="max-width:600px; background:#ffffff; padding:20px; margin:auto; border-radius:8px;">

								    <h2>
								      Welcome to LMS,
								      <span style="color:#007bff; font-weight:bold;">%s</span>!
								    </h2>

								    <p>Thank you for signing up with LMS. Your account has been successfully created.</p>

								    <p><b>Email:</b> %s</p>

								    <p>
								      Click the button below to log in and start learning:
								    </p>

								    <p>
								      <a href="http://localhost:4200/login"
								         style="background:#007bff; color:white; border-radius:6px;
								                padding:10px 18px; text-decoration:none; display:inline-block;">
								        Login to LMS
								      </a>
								    </p>

								    <p style="margin-top:30px;">
								      If you did not create this account, please contact our support team immediately.
								    </p>

								    <p>
								      Regards,<br>
								      <b>LMS Team</b>
								    </p>

								    <hr style="border:none; border-top:1px solid #e0e0e0; margin-top:30px;">

								    <p style="font-size:12px; color:#888888; text-align:center;">
								      © 2026 LMS. All rights reserved.
								    </p>

								  </div>
								</body>
								</html>
								""",
						user.getFirstname(), user.getEmail()
//			            user.getPassword()
				);

				helper.setText(body, true); // TRUE = HTML

				javamailsender.send(mimeMessage);

			} catch (Exception e) {
				e.printStackTrace();
			}
			ResponseStructure<User> responseStructure = new ResponseStructure<User>();
			responseStructure.setMessage("user created successfully");
			responseStructure.setStatus(HttpStatus.CREATED.value());
			responseStructure.setData(usersdto);
			return new ResponseEntity<ResponseStructure<User>>(responseStructure, HttpStatus.CREATED);
		} else {
			throw new UserAlreadyExistsException("user with this email already exists");
		}
	}

	public ResponseEntity<ResponseStructure<?>> loginuser(String email, String password) {
		  
		AddTrainer trainer=trainerrepo.findBypersonalemailid(email);
		System.err.println(trainer +"trainer");
		if(trainer!=null)
		{
			String token = jwt.generetatoken(email);
			TrainerLoginResponseDto response=new TrainerLoginResponseDto ();
			response.setToken(token);
		    response.setEmail(trainer.getPersonalemailid());
		    response.setFirstname(trainer.getTrainername());
		    response.setUserid(trainer.getTrainerid());
		    response.setRole(trainer.getRole());
			
			
//			  You can get this from user entity if you have role field
			ResponseStructure<?> responseStructure = new ResponseStructure<User>();
			responseStructure.setMessage("user successfully logined");
			responseStructure.setStatus(HttpStatus.OK.value());
			responseStructure.setData(response);
			return new ResponseEntity<ResponseStructure<?>>(responseStructure, HttpStatus.OK);	
		}
		User user = userdao.finduserbyemail(email);
		if (user == null) {
			ResponseStructure<?> structure = new ResponseStructure<User>();
			structure.setMessage("user not found");
			structure.setStatus(HttpStatus.UNAUTHORIZED.value());
			return new ResponseEntity<>(structure, HttpStatus.UNAUTHORIZED);
		}
		String encryptedPassword = user.getPassword();
		if (!passwordEncoder.matches(password, encryptedPassword)) {
			ResponseStructure<User> structure = new ResponseStructure<User>();
			structure.setMessage("Invalid password");
			structure.setStatus(HttpStatus.UNAUTHORIZED.value());
			structure.setData(null);
			return new ResponseEntity<>(structure, HttpStatus.UNAUTHORIZED);
		}
		if (email != null&&trainer==null) {
			String token = jwt.generetatoken(email);
			System.out.println(user.getId());
//			 Create login response DTO with all user details
				LoginResponseDto loginResponse = new LoginResponseDto();
			loginResponse.setToken(token);
			loginResponse.setRole(user.getRole());
			loginResponse.setEmail(user.getEmail());
			loginResponse.setCompanyid(user.getCompanyId());
              loginResponse.setUserid(user.getUserid());
			loginResponse.setFirstname(user.getFirstname());
//			  You can get this from user entity if you have role field
			ResponseStructure<User> responseStructure = new ResponseStructure<User>();
			responseStructure.setMessage("user successfully logined");
			responseStructure.setStatus(HttpStatus.OK.value());
			responseStructure.setData(loginResponse);
			return new ResponseEntity<ResponseStructure<?>>(responseStructure, HttpStatus.OK);
		} else {
			throw new InvalidLoginException("Invalid username or password");
		}

	}

	public ResponseEntity<ResponseStructure<List<User>>> findallusers(int num) {
		List<User> users = userdao.findalluser(num);
		if (users != null && !users.isEmpty()) {
			ResponseStructure<List<User>> structure = new ResponseStructure<>();
			structure.setMessage("Users found");
			structure.setStatus(HttpStatus.OK.value());
			structure.setData(users);
			return new ResponseEntity<ResponseStructure<List<User>>>(structure, HttpStatus.OK);
		}
		ResponseStructure<List<User>> structure = new ResponseStructure<>();
		structure.setData(new ArrayList<>());
		structure.setMessage("No Users found");
		structure.setStatus(HttpStatus.OK.value());
		return new ResponseEntity<ResponseStructure<List<User>>>(structure, HttpStatus.OK);
	}
}
//<p><b>Password:</b> %s</p>