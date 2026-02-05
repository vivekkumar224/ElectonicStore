package com.hcl.electornic.store.dtos;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.hcl.electornic.store.entities.Cart;
import com.hcl.electornic.store.entities.CartItem;
import com.hcl.electornic.store.entities.Product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class CartDto {
	
	private String cartId;
	private Date createdDate;
	private UserDto user;
	private List<CartItemDto> items=new ArrayList();
}
