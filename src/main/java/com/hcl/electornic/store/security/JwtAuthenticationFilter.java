package com.hcl.electornic.store.security;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter{
	@Autowired
	private JwtHelper jwtHelper;
	@Autowired
	private UserDetailsService userDetailsService;
	
	private Logger logger=LoggerFactory.getLogger(JwtAuthenticationFilter.class);

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		// Authorization
		String requestTokenAuthorization = request.getHeader("Authorization");
		logger.info("Header :{}",requestTokenAuthorization);
		
		String userName=null;
		String jwtToken=null;
		if(requestTokenAuthorization!=null && requestTokenAuthorization.startsWith("Bearer"))
		{
			jwtToken = requestTokenAuthorization.substring(7);
			 
			 try {
				 
				userName= jwtHelper.getUsernameFromToken(jwtToken);
			 }
			 catch (IllegalArgumentException e) {
				logger.info("Illegal arugumnent while fetching username");
				e.printStackTrace();
			}
			 catch (ExpiredJwtException e) {
				// TODO: handle exception
				 logger.info("given jwt token is expired");
				 e.printStackTrace();
			}
			 catch (MalformedJwtException e) {
				// TODO: handle exception
				 logger.info("some changes has done in tolken !! invalid token");
				 e.printStackTrace();
			}
			 catch (Exception e) {
				e.printStackTrace();
			}
		}
		else
		{
			logger.info("Invalid Header value!!");
		}
		
		//
		if(userName!=null&& SecurityContextHolder.getContext().getAuthentication()==null)
		{
			UserDetails userDetails = userDetailsService.loadUserByUsername(userName);
			Boolean validateToken = jwtHelper.validateToken(jwtToken, userDetails);
			if(validateToken)
			{
				 UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());
					authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
					
					SecurityContextHolder.getContext().setAuthentication(authenticationToken);
			}
			else
			{
				logger.info("validation failed !!");
			}
		}
		filterChain.doFilter(request, response);
		
	}

}
