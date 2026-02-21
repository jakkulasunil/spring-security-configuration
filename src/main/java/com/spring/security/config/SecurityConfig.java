package com.spring.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	UserDetailsService userDetailsService() {
		UserDetails normalUser = User.withUsername("sunil").password(passwordEncoder().encode("password"))
				.roles("NORMAL").build();
		UserDetails adminUser = User.withUsername("Admin").password(passwordEncoder().encode("password")).roles("Admin")
				.build();
		InMemoryUserDetailsManager inMemoryUserDetailsManager = new InMemoryUserDetailsManager();
		inMemoryUserDetailsManager.createUser(normalUser);
		inMemoryUserDetailsManager.createUser(adminUser);

		return inMemoryUserDetailsManager;

	}

	@Bean
	SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
		httpSecurity.csrf(csrf -> csrf.disable())
				.authorizeHttpRequests(auth -> auth.requestMatchers("/home/admin").hasRole("ADMIN")
						.requestMatchers("/home/normal").hasRole("NORMAL").requestMatchers("/home/public").permitAll()
						.anyRequest().authenticated())
				.formLogin(Customizer.withDefaults());

		return httpSecurity.build();
	}
}
