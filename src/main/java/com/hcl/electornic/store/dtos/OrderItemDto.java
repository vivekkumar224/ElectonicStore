package com.hcl.electornic.store.dtos;



import java.util.Date;
import java.util.List;

import com.hcl.electornic.store.entities.Order;
import com.hcl.electornic.store.entities.OrderItem;
import com.hcl.electornic.store.entities.User;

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
public class OrderItemDto {
	private int orderItemId;

    private int quantity;

    private int totalPrice;

    private ProductDto product;

}
