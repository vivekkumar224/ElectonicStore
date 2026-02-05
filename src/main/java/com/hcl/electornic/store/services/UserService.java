package com.hcl.electornic.store.services;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import com.hcl.electornic.store.dtos.PageableResponse;
import com.hcl.electornic.store.dtos.UserDto;
import com.hcl.electornic.store.entities.User;

public interface UserService {
	
	
	//create
	
	UserDto createUser(UserDto userDto);
	
	//update
	
	UserDto updateUser(UserDto userDto,String userId);
	
	//delete
	void deleteUser(String userId) throws IOException;
	
	//getAllUser
	PageableResponse<UserDto> getAllUser(int pageNumber,int pageSize,String sortBy,String sortDir);
	
	
	//get Single user by email
	UserDto getuserByEmail(String email);
	
	//get Single user by id
	
	UserDto getuserById(String userId);
	
	//search user
	List<UserDto> searchUser(String keyword);
	
	Optional<User> findUserByEmailOptional(String email);

}
