package com.learning.SpringSecEx;

import org.springframework.web.bind.annotation.RestController;

import com.learning.SpringSecEx.jwt.JwtUtils;
import com.learning.SpringSecEx.jwt.LoginRequest;
import com.learning.SpringSecEx.jwt.LoginResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class HelloController {

	   @Autowired
	    private JwtUtils jwtUtils;

	    @Autowired
	    private AuthenticationManager authenticationManager;

	    @GetMapping("/hello")
	    public String sayHello(){
	        return "Hello";
	    }
	    @PostMapping("/signin")
	    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
	        Authentication authentication;
	        try {
	            authentication = (Authentication) authenticationManager
	                    .authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getpassword()));
	        } catch (AuthenticationException exception) {
	            Map<String, Object> map = new HashMap<>();
	            map.put("message", "Bad credentials");
	            map.put("status", false);
	            return new ResponseEntity<Object>(map, HttpStatus.NOT_FOUND);
	        }

	        SecurityContextHolder.getContext().setAuthentication(authentication);

	        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

	        String jwtToken = jwtUtils.generateTokenFromUsername(userDetails);

	        List<String> roles = userDetails.getAuthorities().stream()
	                .map(item -> item.getAuthority())
	                .collect(Collectors.toList());

	        LoginResponse response = new LoginResponse(userDetails.getUsername(), roles, jwtToken);

	        return ResponseEntity.ok(response);
	    }


	    @PreAuthorize("hasRole('USER')")
	    @GetMapping("/user")
	    public String userEndpoint(){
	        return "Hello, User!";
	    }

	    @PreAuthorize("hasRole('ADMIN')")
	    @GetMapping("/admin")
	    public String adminEndpoint(){
	        return "Hello, Admin!";
	    }
	    
	    
	    

}
