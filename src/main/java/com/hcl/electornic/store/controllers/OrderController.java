package com.hcl.electornic.store.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hcl.electornic.store.dtos.ApiResponseMessage;
import com.hcl.electornic.store.dtos.CreateOrderRequest;
import com.hcl.electornic.store.dtos.OrderDto;
import com.hcl.electornic.store.dtos.PageableResponse;
import com.hcl.electornic.store.services.OrderService;

@RestController
@RequestMapping("/orders")
public class OrderController {
	@Autowired
	private OrderService orderSerivce;
	
	@PostMapping
	public ResponseEntity<OrderDto> createOrder(@RequestBody CreateOrderRequest orderRequest)
	{
		OrderDto orderDto = orderSerivce.createOrder(orderRequest);
		
		return new ResponseEntity<OrderDto>(orderDto,HttpStatus.CREATED);
	}
	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/{orderId}")
	public ResponseEntity<ApiResponseMessage> removeOrder(@PathVariable String  orderId)
	{
		orderSerivce.removeOrder(orderId);
		ApiResponseMessage message = ApiResponseMessage.builder()
		                   .message("order deleted successfully")
		                   .success(true)
		                   .status(HttpStatus.OK)
		                   .build();
		
		return new ResponseEntity<ApiResponseMessage>(message,HttpStatus.OK);
	}
	@GetMapping("/users/{userId}")
	public ResponseEntity<List<OrderDto>> getOrderByUser(@PathVariable String userId)
	{
		List<OrderDto> orders = orderSerivce.getOrderByUser(userId);
		
		return new ResponseEntity<List<OrderDto>>(orders,HttpStatus.OK);
	}
	@GetMapping
	public ResponseEntity<PageableResponse<OrderDto>> getAllOrder(
			@RequestParam(value="pageNumber",defaultValue = "0" ,required = false) int pageNumber,
	          @RequestParam(value="pageSize", defaultValue = "10",required = false)int pageSize,
	          @RequestParam(value="sortBy",defaultValue = "billingName" ,required = false) String sortBy,
	          @RequestParam(value="sortDir", defaultValue = "ASC",required = false)String sortDir
			)
	{
		PageableResponse<OrderDto> orders = orderSerivce.getAllOrders(pageNumber, pageSize, sortBy, sortDir);
		
		return new ResponseEntity<PageableResponse<OrderDto>>(orders,HttpStatus.OK);
	}
	

}
