package com.hcl.electornic.store.services.impl;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import org.hibernate.cache.spi.support.AbstractReadWriteAccess.Item;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hcl.electornic.store.dtos.CreateOrderRequest;
import com.hcl.electornic.store.dtos.OrderDto;
import com.hcl.electornic.store.dtos.PageableResponse;
import com.hcl.electornic.store.entities.Cart;
import com.hcl.electornic.store.entities.CartItem;
import com.hcl.electornic.store.entities.Order;
import com.hcl.electornic.store.entities.OrderItem;
import com.hcl.electornic.store.entities.User;
import com.hcl.electornic.store.exceptions.BadAPIRequestException;
import com.hcl.electornic.store.exceptions.ResourceNotFoundException;
import com.hcl.electornic.store.helpers.Helper;
import com.hcl.electornic.store.repositories.CartRepositories;
import com.hcl.electornic.store.repositories.OrderRepo;
import com.hcl.electornic.store.repositories.UserRepository;
import com.hcl.electornic.store.services.OrderService;
@Service
public class OrderServiceImpl implements OrderService {
	@Autowired
	private UserRepository userRepo;
	@Autowired
	private OrderRepo orderRepo;
	@Autowired
	private CartRepositories cartRepo;
	@Autowired
	private ModelMapper mapper;

	@Override
	
	public OrderDto createOrder(CreateOrderRequest orderDto) {
		// TODO Auto-generated method stub
		String userId=orderDto.getUserId();
		String cartId=orderDto.getCartId();
		User user = userRepo.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("user not found for given Id"));
		Cart cart = cartRepo.findById(cartId).orElseThrow(()->new ResourceNotFoundException("cart not found with given cartId"));
		List<CartItem> cartItems = cart.getItems();
		System.out.println("cart_Size"+ cartItems.size());
		if(cartItems.size()<=0)
		{
			throw new BadAPIRequestException("invalid no of items in cart");
			
		}
		else
		{
			
		}
		Order order = Order.builder().
		billingName(orderDto.getBillingName())
		.billingPhone(orderDto.getBillingPhone())
		.billingAddress(orderDto.getBillingAddress())
		.orderedDate(new Date())
		.deliveredDate(null)
		.paymentStatus(orderDto.getPaymentStatus())
		.orderStatus(orderDto.getOrderStatus())
		.orderId(UUID.randomUUID().toString())
		.user(user)
		.build();
		AtomicReference<Integer> orderAmount=new AtomicReference<Integer>(0);
		List<OrderItem> orderItems = cartItems.stream().map(cartItem->
		{
			OrderItem orderItem = OrderItem.builder()
					.quantity(cartItem.getQuantity())
					.product(cartItem.getProduct())
					.totalPrice(cartItem.getQuantity()*cartItem.getProduct().getDiscountedPrice())
			        .order(order)
					.build();
			orderAmount.set(orderAmount.get()+orderItem.getTotalPrice());
			return orderItem;
		}).collect(Collectors.toList());
		order.setOrderItems(orderItems);
		order.setOrderAmount(orderAmount.get());
		
		cart.getItems().clear();
		cartRepo.save(cart);
		Order savedOrder = orderRepo.save(order);
		
		return mapper.map(savedOrder, OrderDto.class);
	}

	@Override
	public void removeOrder(String orderid) {
		// TODO Auto-generated method stub
		Order order = orderRepo.findById(orderid).orElseThrow(()->new ResourceNotFoundException("order not found with given orderId"));
		orderRepo.delete(order);

	}

	@Override
	public PageableResponse<OrderDto> getAllOrders(int pageNumber, int pageSize, String sortBy, String sortDir) {
		// TODO Auto-generated method stub
		Sort sort = (sortDir.equalsIgnoreCase("desc"))?(Sort.by(sortBy).descending()):(Sort.by(sortBy).ascending());
		Pageable pageable=PageRequest.of(pageNumber, pageSize,sort);
		Page<Order> page = orderRepo.findAll(pageable);
		PageableResponse<OrderDto> response = Helper.getPageableResponse(page, OrderDto.class);
		return response;
	}

	@Override
	public List<OrderDto> getOrderByUser(String userId) {
		// TODO Auto-generated method stub
		User user = userRepo.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("user not found for given Id"));
		List<Order> orders = orderRepo.findByUser(user);
		List<OrderDto> orderDtos = orders.stream().map(order->mapper.map(order, OrderDto.class)).collect(Collectors.toList());
		
		return orderDtos;
	}

}
