package com.hcl.electornic.store.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hcl.electornic.store.dtos.AddItemToCartRequest;
import com.hcl.electornic.store.dtos.ApiResponseMessage;
import com.hcl.electornic.store.dtos.CartDto;
import com.hcl.electornic.store.services.CartService;

@RestController
@RequestMapping("/carts")
public class CartController {
	
	@Autowired
	private CartService cartService;
	@PostMapping("/{userId}")
	public ResponseEntity<CartDto> addItemToCart(@PathVariable String userId,@RequestBody AddItemToCartRequest addItemToCartRequest)
	{
		CartDto cart = cartService.addItemToCart(userId, addItemToCartRequest);
		return new ResponseEntity<CartDto>(cart,HttpStatus.CREATED);
	}
	@DeleteMapping("/{userId}/items/{itemId}")
	public ResponseEntity<ApiResponseMessage> removeItemfromCart(@PathVariable String userId,@PathVariable int itemId)
	{
		cartService.removeItemFromCart(userId, itemId);
		
		ApiResponseMessage message = ApiResponseMessage.builder().message("cartItem deleted successfully").success(true).status(HttpStatus.OK).build();
		return new ResponseEntity<ApiResponseMessage>(message,HttpStatus.OK);
	}
	
	@DeleteMapping("/{userId}")
	public ResponseEntity<ApiResponseMessage> clearCart(@PathVariable String userId)
	{
		cartService.clearCart(userId);
		ApiResponseMessage message = ApiResponseMessage.builder().message("cart cleard succesfully").success(true).status(HttpStatus.OK).build();
		return new ResponseEntity<ApiResponseMessage>(message,HttpStatus.OK);
	}
	@GetMapping("/{userId}")
	public ResponseEntity<CartDto> getCartByUser(@PathVariable String userId)
	{
		CartDto cart = cartService.getCartByUser(userId);
		return new ResponseEntity<CartDto>(cart,HttpStatus.OK);
	}
	
	
	

}
