package com.hcl.electornic.store;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import com.hcl.electornic.store.entities.Role;
import com.hcl.electornic.store.repositories.RoleReositories;

@SpringBootApplication
@EnableWebMvc
public class ElectronicStoreApplication implements  CommandLineRunner {

	public static void main(String[] args) {
		SpringApplication.run(ElectronicStoreApplication.class, args);
		
		System.out.println("project started");
		
		
		
	}
	
	


	/*
	 * @Autowired private PasswordEncoder passwordEncoder;
	 */
	@Autowired
	private RoleReositories roleRepo;
	@Value("${role.admin.id}")
	private String role_admin_id;
	@Value("${role.normal.id}")
	private String role_normal_id;
	@Override
	public void run(String... args) throws Exception {
		// TODO Auto-generated method stub
		/*
		 * String password = passwordEncoder.encode("Abhishek@224");
		 * System.out.println("password after encode  "+password);
		 */
		
		try
		{
			/*
			 * String role_admin_id="234jjjjsdaioolldsds"; String
			 * role_normal_id="879jkDdsolckmjosijnmz";
			 */
			Role role_admin = Role.builder()
			     .roleId(role_admin_id)
			     .roleName("ROLE_ADMIN")
			     .build();
			Role role_normal = Role.builder()
			     .roleId(role_normal_id)
			     .roleName("ROLE_NORMAL")
			     .build();
			roleRepo.save(role_admin);
			roleRepo.save(role_normal);
			
			
		}
		catch (Exception e) {
			// TODO: handle exception
		}
		
	}
	
	
	

}
