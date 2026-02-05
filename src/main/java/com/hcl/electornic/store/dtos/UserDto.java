package com.hcl.electornic.store.dtos;

import java.util.HashSet;
import java.util.Set;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import com.hcl.electornic.store.entities.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {

	private String userId;
	@Size(min = 3,max=20,message = "invalid name1!")
	private String name;
    @Email(message = "invalid email")
	@NotBlank(message = "Email is required!")
	private String email;
	@NotBlank(message = "password is required!")
	private String password;
	@Size(min = 4,max = 6,message = "invalid gender!")
	private String gender;
	@NotBlank(message = "write something about yourself!")
	private String about;
	private String user_image_name;
	private Set<RoleDto> roles=new HashSet();

}
