package com.hcl.electornic.store.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hcl.electornic.store.entities.User;

public interface UserRepository extends JpaRepository<User, String> {

      public Optional<User> findByEmail(String email);
      public List<User> findByNameContaining(String keywords);
}
