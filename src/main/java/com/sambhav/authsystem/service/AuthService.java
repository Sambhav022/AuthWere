package com.sambhav.authsystem.service;
import com.sambhav.authsystem.dto.AuthDtos.*; import com.sambhav.authsystem.exception.ApiException; import com.sambhav.authsystem.model.User; import com.sambhav.authsystem.repository.UserRepository;
import java.security.SecureRandom; import java.time.Instant; import java.util.Locale;
import org.springframework.http.HttpStatus; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
@Service public class AuthService {
 private final UserRepository users; private final PasswordEncoder encoder; private final MailService mail; private final JwtService jwt; private final SecureRandom random=new SecureRandom(); private final long otpExpiration;
 public AuthService(UserRepository users,PasswordEncoder encoder,MailService mail,JwtService jwt,@org.springframework.beans.factory.annotation.Value("${app.otp.expiration:600}") long otpExpiration){this.users=users;this.encoder=encoder;this.mail=mail;this.jwt=jwt;this.otpExpiration=otpExpiration;}
 @Transactional public void register(RegisterRequest r){String email=normalize(r.email()); if(users.existsByEmailIgnoreCase(email))throw new ApiException(HttpStatus.CONFLICT,"Email already registered"); User u=new User(email,encoder.encode(r.password()));String otp=issueOtp(u);users.save(u);mail.sendOtp(email,otp);}
 private String issueOtp(User u){String otp=String.format("%06d",random.nextInt(1_000_000));u.setOtpHash(encoder.encode(otp));u.setOtpExpiresAt(Instant.now().plusSeconds(otpExpiration));u.setOtpAttempts(0);return otp;}
 @Transactional public void verify(VerifyOtpRequest r){User u=find(r.email()); if(u.isEnabled())return; if(u.getOtpHash()==null||u.getOtpExpiresAt().isBefore(Instant.now())||u.getOtpAttempts()>=5)throw new ApiException(HttpStatus.BAD_REQUEST,"Invalid or expired OTP");u.setOtpAttempts(u.getOtpAttempts()+1);if(!encoder.matches(r.otp(),u.getOtpHash()))throw new ApiException(HttpStatus.BAD_REQUEST,"Invalid or expired OTP");u.setEnabled(true);u.setOtpHash(null);users.save(u);}
 public TokenResponse login(LoginRequest r){User u=find(r.email());if(!u.isEnabled()||!encoder.matches(r.password(),u.getPassword()))throw new ApiException(HttpStatus.UNAUTHORIZED,"Invalid credentials");return new TokenResponse(jwt.issue(u.getEmail()),"Bearer",jwt.expiration());}
 public User find(String email){return users.findByEmailIgnoreCase(normalize(email)).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"Invalid credentials"));}
 private String normalize(String s){return s.trim().toLowerCase(Locale.ROOT);}
}
