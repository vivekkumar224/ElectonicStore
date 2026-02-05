package com.hcl.electornic.store.services;

import java.util.List;

import com.hcl.electornic.store.dtos.CreateOrderRequest;
import com.hcl.electornic.store.dtos.OrderDto;
import com.hcl.electornic.store.dtos.PageableResponse;

public interface OrderService {
	
	
	//create Order
	
	OrderDto createOrder(CreateOrderRequest orderDto);
	
	//order Remove
	void  removeOrder(String orderid);
	
   List<OrderDto> getOrderByUser(String userId);	
	
	//get orders for user
	
	PageableResponse<OrderDto> getAllOrders(int pageNumber,int pageSize,String sortBy,String sortDir);
	
	//get Orders

}
