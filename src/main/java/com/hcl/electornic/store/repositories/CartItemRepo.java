package com.hcl.electornic.store.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hcl.electornic.store.entities.CartItem;

public interface CartItemRepo extends JpaRepository<CartItem, Integer> {

}
