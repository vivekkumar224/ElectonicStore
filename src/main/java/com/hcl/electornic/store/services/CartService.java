package com.hcl.electornic.store.services;

import com.hcl.electornic.store.dtos.AddItemToCartRequest;
import com.hcl.electornic.store.dtos.CartDto;

public interface CartService {
	
	//add item to cart
	//
	CartDto addItemToCart(String userId,AddItemToCartRequest request);
	
	//remove item from cart
	void removeItemFromCart(String userId,int cartItem);
	//remove item from cart
	void clearCart(String userId);
	
	CartDto getCartByUser(String userId);
	
	

}
