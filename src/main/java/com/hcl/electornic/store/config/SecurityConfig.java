package com.hcl.electornic.store.config;


import java.util.ArrayList;
import java.util.Arrays;

import javax.servlet.Filter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import com.hcl.electornic.store.security.JwtAuthenticationEntryPoint;
import com.hcl.electornic.store.security.JwtAuthenticationFilter;





@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig  {
	public static final String[] PUBLIC_URLS= {"/api/v1/auth/login",
			"/v3/api-docs",
			"/v2/api-docs","/swagger-resources/**","/swagger-ui/**","webjars/**"};
	@Autowired
	private UserDetailsService userDeatilsService;
	@Autowired
	private JwtAuthenticationEntryPoint authenticationEntryPoint;
	@Autowired
	private JwtAuthenticationFilter authenicationFilter;

	
	
	
	/*
	 * @Bean public UserDetailsService userDetailsService() { UserDetails normal =
	 * User.builder() .username("Vivek")
	 * .password(passwordEncoder().encode("Vivek@224")) .roles("NORMAL") .build();
	 * 
	 * UserDetails admin = User.builder() .username("VivekSingh")
	 * .password(passwordEncoder().encode("VivekSingh@224")) .roles("ADMIn")
	 * .build();
	 * 
	 * return new InMemoryUserDetailsManager(normal,admin); }
	 */
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception
	{
		/*
		 * httpSecurity.authorizeRequests() .anyRequest().authenticated().and()
		 * .formLogin() .loginPage("login.html") .loginProcessingUrl("/process-url")
		 * .defaultSuccessUrl("/dasshboard") .failureUrl("/error") .and() .logout()
		 * .logoutUrl("/logout"); return httpSecurity.build();
		 * 
		 */
		
		/*
		 * httpSecurity .csrf() .disable() .authorizeRequests()
		 * .antMatchers("/auth/login") .permitAll() .antMatchers(PUBLIC_URLS)
		 * .permitAll() .antMatchers(HttpMethod.POST, "/users") .permitAll()
		 * .antMatchers("/auth/google") .permitAll()
		 * .antMatchers(HttpMethod.DELETE,"/users/**").hasRole("ADMIN") .anyRequest()
		 * .authenticated() .and() .exceptionHandling()
		 * .authenticationEntryPoint(authenticationEntryPoint) .and()
		 * .sessionManagement() .sessionCreationPolicy(SessionCreationPolicy.STATELESS);
		 * 
		 * httpSecurity.addFilterBefore(this.authenicationFilter,
		 * UsernamePasswordAuthenticationFilter.class);
		 */
		
		return httpSecurity.authorizeHttpRequests(auth->{
			try {
				auth.antMatchers("/auth/login").
						permitAll().antMatchers(PUBLIC_URLS).
						permitAll().antMatchers(HttpMethod.POST,"/users").permitAll().antMatchers("/auth/google").permitAll().
						antMatchers(HttpMethod.DELETE,"/users/**").hasRole("ADMIN") .anyRequest().authenticated()
						.and().exceptionHandling().authenticationEntryPoint(authenticationEntryPoint).and()
						.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}).
		addFilterBefore(this.authenicationFilter, UsernamePasswordAuthenticationFilter.class).build();
		   
		
	}
	
	@Bean
	public DaoAuthenticationProvider authenticationProvider()
	{
		DaoAuthenticationProvider authenticationProvider=new DaoAuthenticationProvider();
		authenticationProvider.setUserDetailsService(userDeatilsService);
		authenticationProvider.setPasswordEncoder(passwordEncoder());
		return authenticationProvider;
				
	}
	@Bean
	public PasswordEncoder passwordEncoder()
	{
		return new BCryptPasswordEncoder();
	}
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception
	{
		return configuration.getAuthenticationManager();
	}
	
	//cors configuration
	@Bean
	public FilterRegistrationBean<Filter> corsFilter()
	{
		UrlBasedCorsConfigurationSource source=new UrlBasedCorsConfigurationSource();
		CorsConfiguration corsConfiguration = new CorsConfiguration();
		corsConfiguration.setAllowCredentials(true);
//		corsConfiguration.setAllowedOrigins(Arrays.asList("http://localhost:4200"));
		corsConfiguration.addAllowedOriginPattern("*");
		corsConfiguration.addAllowedHeader("Authorization");
		corsConfiguration.addAllowedHeader("content-type");
		corsConfiguration.addAllowedHeader("accept");
		corsConfiguration.addAllowedMethod("GET");
		corsConfiguration.addAllowedMethod("POST");
		corsConfiguration.addAllowedMethod("DELETE");
		corsConfiguration.addAllowedMethod("PUT");
		 source.registerCorsConfiguration("/**", corsConfiguration);
		
		FilterRegistrationBean<Filter> filterRegistrationBean=new FilterRegistrationBean<Filter>(new CorsFilter( source));
		filterRegistrationBean.setOrder(-100);
		
		return filterRegistrationBean;
	}
	
	
	

}
