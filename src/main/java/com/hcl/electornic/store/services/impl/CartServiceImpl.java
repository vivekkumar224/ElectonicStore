package com.hcl.electornic.store.services.impl;

import java.util.Date;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.hcl.electornic.store.dtos.AddItemToCartRequest;
import com.hcl.electornic.store.dtos.CartDto;
import com.hcl.electornic.store.entities.Cart;
import com.hcl.electornic.store.entities.CartItem;
import com.hcl.electornic.store.entities.Category;
import com.hcl.electornic.store.entities.Product;
import com.hcl.electornic.store.entities.User;
import com.hcl.electornic.store.exceptions.ResourceNotFoundException;
import com.hcl.electornic.store.repositories.CartItemRepo;
import com.hcl.electornic.store.repositories.CartRepositories;
import com.hcl.electornic.store.repositories.ProductRepo;
import com.hcl.electornic.store.repositories.UserRepository;
import com.hcl.electornic.store.services.CartService;
@Service
public class CartServiceImpl implements CartService {
	@Autowired
	private ProductRepo productRepo;
	@Autowired
	private UserRepository userRepo;
	@Autowired
	private CartRepositories cartRepo;
	@Autowired
	private CartItemRepo cartItemRepo;
	@Autowired
	private ModelMapper mapper;
	

	@Override
	public CartDto addItemToCart(String userId, AddItemToCartRequest request) {
		// TODO Auto-generated method stub
		
		Integer quantity = request.getQuantity();
		String productId = request.getProductId();
		Product product = productRepo.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("product not found with given id"));
		User user = userRepo.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("user not found for given Id"));
		Cart cart = null;
		try
		{
			cart=cartRepo.findByUser(user).get();
		}
		catch (NoSuchElementException e) {
			// TODO: handle exception
			cart=new Cart();
			cart.setCartId(UUID.randomUUID().toString());
			cart.setCreatedDate(new Date());
		}
		//perform cart operation
		//if cart items already available then update
		AtomicReference<Boolean> updated=new AtomicReference<Boolean>(false);
		List<CartItem> items = cart.getItems();
		items = items.stream().map(item->{
			
			if(item.getProduct().getProductId().equals(productId))
			{
				//item alrady presernt in cart
				item.setQuantity(quantity);
				item.setTotalPrice(quantity*product.getDiscountedPrice());
				updated.set(true);
			}
			return item;
		}).collect(Collectors.toList());
		//cart.setItems(updatedItems);
		
		if(!updated.get())
		{
			CartItem cartItem = CartItem.builder()
			        .quantity(quantity)
			        .totalPrice(quantity*product.getDiscountedPrice())
			        .cart(cart)
			        .product(product)
			        .build();
			cart.getItems().add(cartItem);
		}
		
		
		cart.setUser(user);
		Cart savedCart = cartRepo.save(cart);
		
		return mapper.map(savedCart, CartDto.class);
	}

	@Override
	public void removeItemFromCart(String userId, int cartItem) {
		// TODO Auto-generated method stub
		CartItem item = cartItemRepo.findById(cartItem).orElseThrow(()->new ResourceNotFoundException("cartItem not found with geven cartItem"));
		cartItemRepo.delete(item);
		

	}

	@Override
	public void clearCart(String userId) {
		// TODO Auto-generated method stub
		User user = userRepo.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("user not found for given Id"));
		Cart cart = cartRepo.findByUser(user).orElseThrow(()->new ResourceNotFoundException("cart for given user is not found"));
		cart.getItems().clear();
		cartRepo.save(cart);

	}

	@Override
	public CartDto getCartByUser(String userId) {
		// TODO Auto-generated method stub
		User user = userRepo.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("user not found for given Id"));
		Cart cart = cartRepo.findByUser(user).orElseThrow(()->new ResourceNotFoundException("cart for given user is not found"));
		return mapper.map(cart, CartDto.class);
	}

}
