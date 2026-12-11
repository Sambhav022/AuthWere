package com.sambhav.authsystem.dto;
import jakarta.validation.constraints.*;
public final class AuthDtos {
 private AuthDtos(){}
 public record RegisterRequest(@Email @NotBlank String email,@NotBlank @Size(min=8,max=128) String password){}
 public record VerifyOtpRequest(@Email @NotBlank String email,@NotBlank @Pattern(regexp="\\d{6}") String otp){}
 public record LoginRequest(@Email @NotBlank String email,@NotBlank String password){}
 public record TokenResponse(String token,String tokenType,long expiresIn){}
 public record UserResponse(Long id,String email,boolean enabled){}
}
