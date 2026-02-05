package com.hcl.electornic.store.exceptions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.annotation.ResponseStatusExceptionResolver;

import com.hcl.electornic.store.dtos.ApiResponseMessage;


@ControllerAdvice
public class GlobalExceptionHnadler extends ResponseStatusExceptionResolver{
	
	private Logger logger=LoggerFactory.getLogger(GlobalExceptionHnadler.class);
	
	//handler resource not found Exception
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiResponseMessage> resourceNotFoundExceptionHandler(ResourceNotFoundException ex)
	{
		logger.info("Exception handler invorked!!");
		ApiResponseMessage message = ApiResponseMessage.builder().message(ex.getMessage()).success(true).status(HttpStatus.NOT_FOUND).build();
		return new ResponseEntity<ApiResponseMessage>(message,HttpStatus.NOT_FOUND);
	}
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex)
	{
         List<ObjectError> allErrors = ex.getBindingResult().getAllErrors();
         Map<String ,Object> response=new HashMap<String, Object>();
         allErrors.stream().forEach(objectError->{
        	 String message = objectError.getDefaultMessage();
        	 String field = ((FieldError)objectError).getField();
        	 response.put(field, message);
         });
         return new ResponseEntity<Map<String,Object>>(response,HttpStatus.BAD_REQUEST);
	}
	public ResponseEntity<ApiResponseMessage> badRequestExceptionHandler(BadAPIRequestException ex)
	{
		logger.info("Exception handler invorked!!");
		ApiResponseMessage message = ApiResponseMessage.builder().message(ex.getMessage()).success(true).status(HttpStatus.BAD_REQUEST).build();
		return new ResponseEntity<ApiResponseMessage>(message,HttpStatus.BAD_REQUEST);
	}
	

}

