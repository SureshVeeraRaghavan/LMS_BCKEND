package com.lms.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.lms.config.ResponseStructure;
import com.lms.dao.UpdateOtpStatusDao;
import com.lms.entity.PasswordResetToken;
import com.lms.entity.SendOtp;
import com.lms.entity.User;
import com.lms.repository.PasswordResetTokenRepository;
import com.lms.repository.SendOtpRepository;
import com.lms.repository.UserRepository;
import com.lms.utils.jwtutil;

import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ForgotPasswordService {

	@Autowired
	private SendOtpRepository sendOtpRepository;
	@Autowired
	UserRepository userrepo;
	@Autowired
	jwtutil jwtutil;
	@Autowired
	private JavaMailSender javamailsender;
	@Autowired
	UpdateOtpStatusDao updateotpstatus;
	@Autowired
	PasswordResetTokenRepository passreset;
	
	@Autowired
	MongoOperations mongoOperations;
	
	

	BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	public ResponseEntity<ResponseStructure<List<SendOtp>>> sendOtp(String mailId) {
		log.info("Sendotp service called");
		System.out.println(mailId);
		try {
			if (mailId != null && !mailId.isBlank()) {
				User usermail = userrepo.email(mailId);
				System.out.println(usermail);
				if (usermail != null) {
					String otpCode = jwtutil.generateOtp();
					log.info(otpCode);
					generatemailforchangepassword(mailId);
					System.out.println("generate");
					SendOtp otpEntity = new SendOtp();
					otpEntity.setOtp(otpCode);
					otpEntity.setUserId(mailId);
					otpEntity.setOtpStatus("A");
					LocalDateTime currentDateTime = LocalDateTime.now();
					otpEntity.setOtpCreatedDateTime(currentDateTime);
					otpEntity.setOtpExpiryDateTime(currentDateTime.plusMinutes(5));
					sendOtpRepository.save(otpEntity);
					ResponseStructure<List<SendOtp>> responseStructure = new ResponseStructure<>();
					responseStructure.setMessage("Your OTP has been sent successfully");
					responseStructure.setStatus(HttpStatus.CREATED.value());
					responseStructure.setData(mailId);
					return new ResponseEntity<ResponseStructure<List<SendOtp>>>(responseStructure, HttpStatus.OK);
				} else {

					ResponseStructure<List<SendOtp>> responseStructure = new ResponseStructure<>();
					responseStructure.setMessage("No user found");
					responseStructure.setStatus(HttpStatus.CREATED.value());
					responseStructure.setData(mailId);

					return new ResponseEntity<ResponseStructure<List<SendOtp>>>(responseStructure, HttpStatus.OK);
				}
			}
		} catch (Exception e) {
			log.error("Error occurred while encrypting obj {}", e);
			ResponseStructure<List<SendOtp>> responseStructure = new ResponseStructure<>();
			responseStructure.setMessage("Failed to encrypt object");
			responseStructure.setStatus(HttpStatus.CREATED.value());
			responseStructure.setData(mailId);

			return new ResponseEntity<ResponseStructure<List<SendOtp>>>(responseStructure, HttpStatus.OK);
		}
		return null;

	}

	private void generateAndSendOtp(String mailId, String otpCode) {
		log.info("send otp to mail service called");
		try {
			MimeMessage mimeMessage = javamailsender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
			helper.setFrom("LMS <no-reply@accounts.google.com>");
			helper.setTo(mailId);
			helper.setSubject("Password Reset Request");
			String body = String.format("""
					<!DOCTYPE html>
					<html>
					<head>
					<style>
					.container {
					  max-width: 600px;
					  margin: auto;
					  padding: 20px;
					  font-family: 'Poppins', sans-serif;
					  border: 1px solid #e0e0e0;
					  border-radius: 8px;
					  background-color: #f9f9f9;
					}
					.header {
					  text-align: center;
					  padding-bottom: 10px;
					  color: #262A5D;
					  font-size: 24px;
					  font-weight: bold;
					}
					.otp-box {
					  margin: 20px auto;
					  padding: 15px 30px;
					  font-size: 28px;
					  font-weight: bold;
					  color: #ffffff;
					  background-color: #262A5D;
					  width: fit-content;
					  border-radius: 8px;
					  letter-spacing: 8px;
					}
					.message {
					  font-size: 16px;
					  color: #333333;
					  text-align: center;
					}
					.footer {
					  margin-top: 30px;
					  font-size: 12px;
					  color: #888888;
					  text-align: center;
					}
					</style>
					</head>
					<body>
					<div class="container">
					  <div class="header">Your One-Time Password (OTP)</div>
					  <div class="message">
					    Please use the OTP below to verify your identity.
					    This OTP is valid for the next 5 minutes.
					  </div>
					  <div class="otp-box">%s</div>
					  <div class="message">
					    If you did not request this code, please ignore this email or contact support.
					  </div>
					  <div class="footer">© 2026 LMS. All rights reserved.</div>
					</div>
					</body>
					</html>
					""", otpCode

			);
			helper.setText(body, true); // TRUE = HTML
			javamailsender.send(mimeMessage);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void generatemailforchangepassword(String mailId) {
		log.info("send reset password mail service called");

		try {

			String token = UUID.randomUUID().toString();

			PasswordResetToken resetToken = new PasswordResetToken();
			resetToken.setEmail(mailId);
			resetToken.setToken(token);
			resetToken.setUsed(false);
			resetToken.setExpiryDateTime(LocalDateTime.now().plusMinutes(5));
			passreset.save(resetToken);

			String resetLink = "http://localhost:4200/new-password?token=" + token;

			MimeMessage mimeMessage = javamailsender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

			helper.setFrom("LMS <no-reply@accounts.google.com>");
			helper.setTo(mailId);
			helper.setSubject("Password Reset Request");

			// 4️⃣ Inject reset link into HTML
			String body = String.format("""
					<!DOCTYPE html>
					<html>
					<head>
					<style>
					.container {
					  max-width: 600px;
					  margin: auto;
					  padding: 20px;
					  font-family: 'Poppins', sans-serif;
					  border: 1px solid #e0e0e0;
					  border-radius: 8px;
					  background-color: #f9f9f9;
					}
					.header {
					  text-align: center;
					  padding-bottom: 10px;
					  color: #262A5D;
					  font-size: 24px;
					  font-weight: bold;
					}
					.reset-box {
					  margin: 20px auto;
					  padding: 15px 30px;
					  font-size: 18px;
					  font-weight: bold;
					  background-color: #262A5D;
					  width: fit-content;
					  border-radius: 8px;
					}
					.reset-box a {
					  color: #ffffff;
					  text-decoration: none;
					}
					.message {
					  font-size: 16px;
					  color: #333333;
					  text-align: center;
					}
					.footer {
					  margin-top: 30px;
					  font-size: 12px;
					  color: #888888;
					  text-align: center;
					}
					</style>
					</head>

					<body>
					<div class="container">
					  <div class="header">Reset Your Password</div>

					  <div class="message">
					    We received a request to reset your password.
					    Click the button below to create a new password.
					  </div>

					  <div class="reset-box">
					    <a href="%s">Reset Password</a>
					  </div>

					  <div class="message">
					    This link is valid for the next <strong>15 minutes</strong>
					    and can be used <strong>only once</strong>.
					  </div>

					  <div class="message">
					    If you did not request this, please ignore this email or contact support.
					  </div>

					  <div class="footer">© 2026 LMS. All rights reserved.</div>
					</div>
					</body>
					</html>
					""", resetLink);

			helper.setText(body, true); // true = HTML
			javamailsender.send(mimeMessage);

		} catch (Exception e) {
			log.error("Error sending reset password mail", e);
		}
	}

	public ResponseEntity<ResponseStructure<List<SendOtp>>> verifyCode(SendOtp userDto) {

		log.info("Verify code service called");
		try {
			if (userDto.getUserId() != null && userDto.getOtp() != null) {
				SendOtp otpEntity = sendOtpRepository.findValidOtp(userDto.getUserId(), userDto.getOtp());
				System.out.println(otpEntity.getId() + "gowtha");
				if (otpEntity.getOtpExpiryDateTime().isAfter(LocalDateTime.now()) && otpEntity != null) {
					updateotpstatus.UpdateOtpStatuDao(otpEntity.getId());
					ResponseStructure<List<SendOtp>> responseStructure = new ResponseStructure<>();
					responseStructure.setMessage("OTP not expired");
					responseStructure.setStatus(HttpStatus.OK.value());
					responseStructure.setData(otpEntity.getUserId());
					return new ResponseEntity<ResponseStructure<List<SendOtp>>>(responseStructure, HttpStatus.OK);
				} else {
					ResponseStructure<List<SendOtp>> responseStructure = new ResponseStructure<>();
					responseStructure.setMessage("OTP  expired");
					responseStructure.setStatus(HttpStatus.GONE.value());
//					responseStructure.setData(mailId);
					return new ResponseEntity<ResponseStructure<List<SendOtp>>>(responseStructure, HttpStatus.OK);
				}
			} else {
				ResponseStructure<List<SendOtp>> responseStructure = new ResponseStructure<>();
				responseStructure.setMessage("Incorrect OTp");
				responseStructure.setStatus(HttpStatus.CREATED.value());
//				responseStructure.setData(mailId);
				return new ResponseEntity<ResponseStructure<List<SendOtp>>>(responseStructure, HttpStatus.OK);
			}
		} catch (Exception e) {
			log.error("Error occurred while verifying OTP {}", e);
			ResponseStructure<List<SendOtp>> responseStructure = new ResponseStructure<>();
			responseStructure.setMessage("Invalid OTP");
			responseStructure.setStatus(HttpStatus.BAD_REQUEST.value());
//			responseStructure.setData(mailId);
			return new ResponseEntity<ResponseStructure<List<SendOtp>>>(responseStructure, HttpStatus.OK);
		}
	}

	public ResponseEntity<ResponseStructure<List<User>>> changePassword(User userDto) {

		System.err.print(userDto +"mail");
		try {
			log.info("Changepassword service method called");
			if (userDto != null && userDto.getId() != null && !userDto.getId().isBlank()) {

				System.out.println("is this correct");
				User usermail = userrepo.email(userDto.getId());
				System.err.println(usermail.getEmail() + "working");
				PasswordResetToken pass = passreset.email(usermail.getEmail());
				System.out.println(pass + "expire");
				if (pass != null&&pass.getExpiryDateTime().isAfter(LocalDateTime.now()) ) {
					System.out.println(pass + "working perfectly");
					System.err.println(pass.getId());
					System.out.println(usermail);
					System.out.println(userDto.getEmail());
					updateotpstatus.Updatepassword(usermail.getId(), userDto.getPassword(), pass.getId());
					ResponseStructure<List<User>> responseStructure = new ResponseStructure<>();
					responseStructure.setMessage("Your password has been reset successfully");
					responseStructure.setStatus(HttpStatus.OK.value());
//						responseStructure.setData(mailId);
					return new ResponseEntity<ResponseStructure<List<User>>>(responseStructure, HttpStatus.OK);
				} else {
					ResponseStructure<List<User>> responseStructure = new ResponseStructure<>();
					responseStructure.setMessage("Password reset link has expired");
					responseStructure.setStatus(HttpStatus.GONE.value());
//					responseStructure.setData(mailId);
					return new ResponseEntity<ResponseStructure<List<User>>>(responseStructure, HttpStatus.OK);
				}
			} else {
				ResponseStructure<List<User>> responseStructure = new ResponseStructure<>();
				responseStructure.setMessage("mail id is null or empty");
				responseStructure.setStatus(HttpStatus.OK.value());
//				responseStructure.setData(mailId);
				return new ResponseEntity<ResponseStructure<List<User>>>(responseStructure, HttpStatus.OK);
			}
		} catch (Exception e) {
			ResponseStructure<List<User>> responseStructure = new ResponseStructure<>();
			responseStructure.setMessage("mail id is null or empty error");
			responseStructure.setStatus(HttpStatus.OK.value());
//			responseStructure.setData(mailId);
			return new ResponseEntity<ResponseStructure<List<User>>>(responseStructure, HttpStatus.OK);
		}

	}

}