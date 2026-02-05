package com.hcl.electornic.store.services.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.hcl.electornic.store.dtos.PageableResponse;
import com.hcl.electornic.store.dtos.UserDto;
import com.hcl.electornic.store.entities.Role;
import com.hcl.electornic.store.entities.User;
import com.hcl.electornic.store.exceptions.ResourceNotFoundException;
import com.hcl.electornic.store.helpers.Helper;
import com.hcl.electornic.store.repositories.RoleReositories;
import com.hcl.electornic.store.repositories.UserRepository;
import com.hcl.electornic.store.services.UserService;

@Service
public class UsersServieImpl implements UserService {

	@Autowired
	private UserRepository userRepositories;
	@Autowired
	private RoleReositories roleRepo;
	@Autowired
	private ModelMapper mapper;
	@Value("${user.profile.image.path}")
	private String path;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Value("${role.normal.id}")
	private String role_normal_id;

	@Override
	public UserDto createUser(UserDto userDto) {
		// TODO Auto-generated method stub
		String userId = UUID.randomUUID().toString();
		userDto.setUserId(userId);
		userDto.setPassword(passwordEncoder.encode(userDto.getPassword()));
		// dto to entity
		Role role = roleRepo.findById(role_normal_id).orElseThrow(()->new ResourceNotFoundException("role not avaliable with given role id"));
		User user = dtoToEntity(userDto);
		user.getRoles().add(role);
		User savedUser = userRepositories.save(user);
		// entity to dto
		UserDto newDto = entityToDto(savedUser);
		return newDto;
	}

	@Override
	public UserDto updateUser(UserDto userDto, String userId) {
		// TODO Auto-generated method stub
		User user = userRepositories.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("user not found for given Id"));
		user.setName(userDto.getName());
		user.setPassword(passwordEncoder.encode(userDto.getPassword()));
		user.setGender(userDto.getGender());
		user.setAbout(userDto.getAbout());
		user.setUser_image_name(userDto.getUser_image_name());
		User updatedUser = userRepositories.save(user);
		UserDto updatedDto = entityToDto(updatedUser);
		return updatedDto;
	}

	@Override
	public void deleteUser(String userId) throws IOException {
		// TODO Auto-generated method stub
		User user = userRepositories.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("user not found for given Id"));
		
		String fullpath=path+user.getUser_image_name();
		Path path=Paths.get(fullpath);
		Files.delete(path);
		userRepositories.delete(user);

	}

	@Override
	public PageableResponse<UserDto> getAllUser(int pageNumber,int pageSize,String sortBy,String sortDir) {
		// TODO Auto-generated method stub
		Sort sort = (sortDir.equalsIgnoreCase("desc"))?(Sort.by(sortBy).descending()):(Sort.by(sortBy).ascending());
		Pageable pageable=PageRequest.of(pageNumber, pageSize,sort);
		Page<User> page = userRepositories.findAll(pageable);
		PageableResponse<UserDto> pageableResponse = Helper.getPageableResponse(page, UserDto.class);
		
		return pageableResponse;
	}

	@Override
	public UserDto getuserByEmail(String email) {
		// TODO Auto-generated method stub
		User user = userRepositories.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("user not found with given email"));
		UserDto userDto = entityToDto(user);
		return userDto;
	}

	@Override
	public UserDto getuserById(String userId) {
		// TODO Auto-generated method stub
		User user = userRepositories.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("user not found for given keyword"));
		UserDto userDto = entityToDto(user);
		return userDto;
	}

	@Override
	public List<UserDto> searchUser(String keyword) {
		// TODO Auto-generated method stub
		List<User> users = userRepositories.findByNameContaining(keyword);
		List<UserDto> userDtos = users.stream().map(userDto -> entityToDto(userDto)).collect(Collectors.toList());
		return userDtos;
	}

	private UserDto entityToDto(User savedUser) {
		
		return mapper.map(savedUser, UserDto.class);
	}

	private User dtoToEntity(UserDto userDto) {

		return mapper.map(userDto, User.class);
	}

	@Override
	public Optional<User> findUserByEmailOptional(String email) {
		// TODO Auto-generated method stub
		return userRepositories.findByEmail(email);
	}

}
