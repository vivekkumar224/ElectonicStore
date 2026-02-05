package com.hcl.electornic.store.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hcl.electornic.store.entities.OrderItem;

public interface OrderItemRepo extends JpaRepository<OrderItem, Integer> {

}
