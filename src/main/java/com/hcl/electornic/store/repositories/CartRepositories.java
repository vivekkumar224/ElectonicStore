package com.hcl.electornic.store.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hcl.electornic.store.entities.Cart;
import com.hcl.electornic.store.entities.User;

public interface CartRepositories extends JpaRepository<Cart, String> {
	
	
	Optional<Cart> findByUser(User user);

}
