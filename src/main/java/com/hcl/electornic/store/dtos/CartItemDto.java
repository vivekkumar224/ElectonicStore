package com.hcl.electornic.store.dtos;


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
public class CartItemDto {
	private Integer cartItemd;
	private ProductDto product;
	private Integer quantity;

	private Integer totalPrice;
	
	

}
