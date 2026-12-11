package com.sambhav.authsystem.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="users", uniqueConstraints=@UniqueConstraint(name="uk_user_email", columnNames="email"))
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=320) private String email;
 @Column(nullable=false) private String password;
 @Column(nullable=false) private boolean enabled;
 @Column(nullable=false) private Instant createdAt;
 private String otpHash; private Instant otpExpiresAt; private int otpAttempts;
 protected User() {}
 public User(String email,String password){this.email=email;this.password=password;this.createdAt=Instant.now();}
 public Long getId(){return id;} public String getEmail(){return email;} public String getPassword(){return password;}
 public boolean isEnabled(){return enabled;} public void setEnabled(boolean v){enabled=v;}
 public String getOtpHash(){return otpHash;} public void setOtpHash(String v){otpHash=v;}
 public Instant getOtpExpiresAt(){return otpExpiresAt;} public void setOtpExpiresAt(Instant v){otpExpiresAt=v;}
 public int getOtpAttempts(){return otpAttempts;} public void setOtpAttempts(int v){otpAttempts=v;}
}
