package com.sambhav.authsystem.controller;
import com.sambhav.authsystem.config.SecurityConfig.JwtFilter;
import com.sambhav.authsystem.dto.AuthDtos.*;
import com.sambhav.authsystem.model.User;
import com.sambhav.authsystem.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final AuthService auth; private final JwtFilter filter;
 public AuthController(AuthService auth,JwtFilter filter){this.auth=auth;this.filter=filter;}
 @PostMapping("/register") public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest r){auth.register(r);return ResponseEntity.accepted().build();}
 @PostMapping("/verify") public ResponseEntity<Void> verify(@Valid @RequestBody VerifyOtpRequest r){auth.verify(r);return ResponseEntity.ok().build();}
 @PostMapping("/login") public TokenResponse login(@Valid @RequestBody LoginRequest r){return auth.login(r);}
 @GetMapping("/me") public UserResponse me(Authentication a){User u=auth.find(a.getName());return new UserResponse(u.getId(),u.getEmail(),u.isEnabled());}
 @PostMapping("/logout") public ResponseEntity<Void> logout(@RequestHeader(value="Authorization",required=false) String h){if(h!=null&&h.startsWith("Bearer "))filter.revoke(h.substring(7));return ResponseEntity.noContent().build();}
}
