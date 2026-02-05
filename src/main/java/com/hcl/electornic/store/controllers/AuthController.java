package com.hcl.electornic.store.controllers;

import java.io.IOException;
import java.security.Principal;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken.Payload;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier.Builder;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.hcl.electornic.store.dtos.JwtReponse;
import com.hcl.electornic.store.dtos.JwtRequest;
import com.hcl.electornic.store.dtos.UserDto;
import com.hcl.electornic.store.entities.User;
import com.hcl.electornic.store.exceptions.ApiException;
import com.hcl.electornic.store.security.JwtHelper;
import com.hcl.electornic.store.services.UserService;



@RestController
@RequestMapping("/auth")
//@CrossOrigin("*")
public class AuthController {
	@Autowired
	private UserDetailsService userdetailsService;
	@Autowired
	private AuthenticationManager manager;
	@Autowired
	private UserService userService;
	@Autowired
	private JwtHelper tokenHelper;
	@Autowired
	private ModelMapper mapper;
	
	@Value("${googleClientId}")
    private String googleClientId;
    @Value("${newPassword}")
    private String newPassword;
	
	private Logger logger=LoggerFactory.getLogger(AuthController.class);
	@GetMapping("/current")
	public ResponseEntity<UserDto> getCurrentuser(Principal principal)
	{
		
		String name = principal.getName();
		UserDto user = mapper.map(userdetailsService.loadUserByUsername(name),UserDto.class);
		
		return new ResponseEntity<UserDto>(user,HttpStatus.OK);
	}
	
	@PostMapping("/login")
	public ResponseEntity<JwtReponse> createToken(@RequestBody JwtRequest request)
	{
		this.authenticate(request.getEmail(),request.getPassword());
		
		UserDetails userDetails = this.userdetailsService.loadUserByUsername(request.getEmail());
		String token = this.tokenHelper.generateToken(userDetails);
		
		JwtReponse response=new JwtReponse();
		response.setJwtToken(token);
		response.setUser(mapper.map(userDetails, UserDto.class));
		
		return new ResponseEntity<JwtReponse>(response,HttpStatus.OK);
	}

	
	private void authenticate(String username, String password) {
		// TODO Auto-generated method stub
		
		
		try {
			manager.authenticate(new UsernamePasswordAuthenticationToken(username,password));

		} catch (BadCredentialsException e) {
			// TODO: handle exception
			
			throw new ApiException("invalid username and password ! ");
		}
		
	}
	
	//login with google
	@PostMapping("/google")
	public ResponseEntity<JwtReponse> loginWithGoogle(@RequestBody Map<String, Object> data) throws IOException
	{
		String idToken=data.get("idToken").toString();
		NetHttpTransport transport = new NetHttpTransport();
		JacksonFactory jacksonFactory = JacksonFactory.getDefaultInstance();
		
		Builder builder = new GoogleIdTokenVerifier.Builder(transport,jacksonFactory).setAudience(Collections.singleton(googleClientId));
		
        GoogleIdToken googleIdToken=GoogleIdToken.parse(builder.getJsonFactory(), idToken);
        
        Payload payload = googleIdToken.getPayload();
        logger.info("payload : {}",payload);
        
        String email = payload.getEmail();
        
        User user=null;
        
        user = userService.findUserByEmailOptional(email).orElse(null);
        
        if(user==null)
        {
        	user = this.saveUser(email, data.get("name").toString(), data.get("photoUrl").toString());
        }
       ResponseEntity< JwtReponse> reponse=this.createToken(JwtRequest.builder().email(email).password(newPassword).build());
       
       return reponse;
        
        
    
	}
	 private User saveUser(String email, String name, String photoUrl) {

	        UserDto newUser = UserDto.builder()
	                .name(name)
	                .email(email)
	                .password(newPassword)
	                .user_image_name(photoUrl)
	                .roles(new HashSet<>())
	                .build();

	        UserDto user = userService.createUser(newUser);

	        return this.mapper.map(user, User.class);


	    }

}
