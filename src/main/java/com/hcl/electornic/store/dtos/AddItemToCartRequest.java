package com.hcl.electornic.store.dtos;

import lombok.Data;

@Data
public class AddItemToCartRequest {
	private String productId;
	private Integer quantity;

}
