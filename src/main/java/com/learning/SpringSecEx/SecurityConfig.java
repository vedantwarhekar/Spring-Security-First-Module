package com.learning.SpringSecEx;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import javax.sql.DataSource;
import com.learning.SpringSecEx.jwt.AuthEntryPointJwt;
import com.learning.SpringSecEx.jwt.AuthTokenFilter;

import jakarta.servlet.Filter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
	
	@Autowired
    DataSource dataSource;
	
	 @Autowired
	 private AuthEntryPointJwt unauthorizedHandler;
	
	@Bean
	public AuthTokenFilter authenticationJwtTokenFilter() {
		return new AuthTokenFilter();
	}
	
     @Bean
     public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    	 http.authorizeHttpRequests((requests)->
    			 requests.requestMatchers("/h2-console/**").permitAll()
    			 .requestMatchers("/signin").permitAll()
    			 .anyRequest().authenticated());
      	 http.csrf(customizer -> customizer.disable());
//    	 http.formLogin(Customizer.withDefaults());
//    	 http.httpBasic(Customizer.withDefaults());
      	 http.sessionManagement(session -> 
    	 	session.sessionCreationPolicy(SessionCreationPolicy.STATELESS
         ));
      	 
      	http.exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler));
        //http.httpBasic(withDefaults());
        http.headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions
                        .sameOrigin()
                )
        );
       
        http.addFilterBefore(authenticationJwtTokenFilter(),
                (Class<? extends Filter>) UsernamePasswordAuthenticationFilter.class);
   
    	 
    	 return http.build();
     }
     
     

     @Bean
     public AuthenticationManager authenticationManager(AuthenticationConfiguration builder) throws Exception {
         return builder.getAuthenticationManager();
     }
     
     @Bean
     public JdbcUserDetailsManager userDetailsService(DataSource dataSource) {
         return new JdbcUserDetailsManager(dataSource);
     }

     @Bean
     public CommandLineRunner initData(JdbcUserDetailsManager userDetailsService, PasswordEncoder passwordEncoder) {
         return args -> {
             if (!userDetailsService.userExists("user1")) {
                 UserDetails user1 = User.withUsername("user1")
                         .password(passwordEncoder.encode("password1"))
                         .roles("USER")
                         .build();
                 userDetailsService.createUser(user1);
             }

             if (!userDetailsService.userExists("admin")) {
                 UserDetails admin = User.withUsername("admin")
                         .password(passwordEncoder.encode("password2"))
                         .roles("ADMIN")
                         .build();
                 userDetailsService.createUser(admin);
             }
         };
     }
     
     @Bean
     public PasswordEncoder passwordEncoder() {
    	 return new BCryptPasswordEncoder();
     }
}
