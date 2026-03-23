package com.example.KTGIUAKI.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;

import com.example.KTGIUAKI.service.StudentUserDetailsService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	SecurityFilterChain securityFilterChain(
			HttpSecurity http,
			StudentUserDetailsService userDetailsService,
			ObjectProvider<ClientRegistrationRepository> clientRegistrationRepository
	) throws Exception {
		http
				.userDetailsService(userDetailsService)
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(
								"/",
								"/home",
								"/courses",
								"/login",
								"/register",
								"/error",
								"/css/**",
								"/js/**",
								"/images/**",
								"/webjars/**"
						).permitAll()
						.requestMatchers("/admin/**").hasRole("ADMIN")
						.requestMatchers("/enroll/**", "/my-courses/**").hasRole("STUDENT")
						.anyRequest().authenticated()
				)
				.formLogin(form -> form
						.loginPage("/login")
						.defaultSuccessUrl("/home", true)
						.permitAll()
				)
				.logout(logout -> logout
						.logoutSuccessUrl("/login?logout")
						.permitAll()
				)
				.httpBasic(Customizer.withDefaults());

		// Only enable OAuth2 login if a client registration is configured.
		if (clientRegistrationRepository.getIfAvailable() != null) {
			http.oauth2Login(oauth2 -> oauth2
					.loginPage("/login")
					.defaultSuccessUrl("/home", true)
			);
		}

		return http.build();
	}
}
