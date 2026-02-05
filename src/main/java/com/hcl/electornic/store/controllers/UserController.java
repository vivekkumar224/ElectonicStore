package com.hcl.electornic.store.controllers;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.hcl.electornic.store.dtos.ApiResponseMessage;
import com.hcl.electornic.store.dtos.ImageResponse;
import com.hcl.electornic.store.dtos.PageableResponse;
import com.hcl.electornic.store.dtos.UserDto;
import com.hcl.electornic.store.services.FileService;
import com.hcl.electornic.store.services.UserService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;




@RestController
@RequestMapping("/users")
//@CrossOrigin("*")
@Api(value = "userController",description = "This APis related to perform user operations!!")
public class UserController {
	@Autowired
	private UserService userService;
	@Autowired
	private FileService fileService;
	@Value("${user.profile.image.path}")
	private String path;
	
	//create
	@PostMapping()
	public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserDto userDto)
	{
		UserDto user = userService.createUser(userDto);
		
		
		return new ResponseEntity<UserDto>(user,HttpStatus.CREATED);
	}
	
	//update
	@PutMapping("/{userId}")
	public ResponseEntity<UserDto> updateUser(@PathVariable String userId,@Valid @RequestBody UserDto userDto)
	{
		UserDto updateduser = userService.updateUser(userDto,userId);
		
		
		return new ResponseEntity<UserDto>(updateduser,HttpStatus.OK);
	}
	
	//delete
	@DeleteMapping("/{userId}")
	public ResponseEntity<ApiResponseMessage> deleteUser(@PathVariable String userId) throws IOException{
		
		userService.deleteUser(userId);
		ApiResponseMessage message = ApiResponseMessage.builder().message("User is deleted succesfully!").success(true).status(HttpStatus.OK).build();
		return new ResponseEntity<ApiResponseMessage>(message,HttpStatus.OK);
		
		
	}
	
	//get all user
	@GetMapping
	@ApiOperation(value = "get All users", response = ResponseEntity.class,tags = {"user-controller"})
	@ApiResponses(value = {
			            @ApiResponse(code = 200,message = "Sucess |)OK"),
			            @ApiResponse(code = 401,message = "unAuthorized")
	})
	public ResponseEntity<PageableResponse<UserDto>> getAllUser(
			          @RequestParam(value="pageNumber",defaultValue = "0" ,required = false) int pageNumber,
			          @RequestParam(value="pageSize", defaultValue = "10",required = false)int pageSize,
			          @RequestParam(value="sortBy",defaultValue = "name" ,required = false) String sortBy,
			          @RequestParam(value="sortDir", defaultValue = "ASC",required = false)String sortDir
			){
		
		PageableResponse<UserDto> users = userService.getAllUser(pageNumber,pageSize,sortBy,sortDir);
		return new ResponseEntity<PageableResponse<UserDto>>(users,HttpStatus.OK);
		
	}
	
	//get user by email
	@GetMapping("/email/{userEmail}")
	public ResponseEntity<UserDto> getByEmail(@PathVariable String userEmail)
	{
		UserDto userDto = userService.getuserByEmail(userEmail);
		return new ResponseEntity<UserDto>(userDto,HttpStatus.OK);
	}
	
	//get user by ID
	@GetMapping("/{userId}")
	public ResponseEntity<UserDto> getByUserId(@PathVariable String userId)
	{
		UserDto userDto = userService.getuserById(userId);
		return new ResponseEntity<UserDto>(userDto,HttpStatus.OK);
	}
	
	//search user
	@GetMapping("/search/{keywords}")
	public ResponseEntity<List<UserDto>> searchByName(@PathVariable String keywords)
	{
		List<UserDto> userDtos = userService.searchUser(keywords);
		return new ResponseEntity<List<UserDto>>(userDtos,HttpStatus.OK);
	}
	
	//upload image
	@PostMapping("image/{userId}")
	public ResponseEntity<ImageResponse> uploadImage(@PathVariable String userId,@RequestParam("userImage")MultipartFile userImage) throws IOException
	{
		String uploadImage = fileService.uploadImage(userImage, path);
		UserDto userDto = userService.getuserById(userId);
		userDto.setUser_image_name(uploadImage);
		userService.updateUser(userDto, userId);
		ImageResponse imageResponse=ImageResponse.builder().
				imageName(uploadImage).
				message("image uploaded succesfully").
				success(true).status(HttpStatus.CREATED).build();
		
		return new ResponseEntity<ImageResponse>(imageResponse,HttpStatus.CREATED);
		
	}
	
	//server image
	@GetMapping("/image/{userId}")
	public void serveUserImage(@PathVariable String userId,HttpServletResponse response) throws IOException
	{
		UserDto userDto = userService.getuserById(userId);
		InputStream resource = fileService.getResource(path, userDto.getUser_image_name());
		response.setContentType(MediaType.IMAGE_JPEG_VALUE);
		StreamUtils.copy(resource, response.getOutputStream());
	}
	

}
