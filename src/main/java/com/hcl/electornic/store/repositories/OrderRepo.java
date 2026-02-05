package com.hcl.electornic.store.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hcl.electornic.store.entities.Order;
import com.hcl.electornic.store.entities.User;

public interface OrderRepo extends JpaRepository<Order, String> {
	
	
	List<Order> findByUser(User user);

}
