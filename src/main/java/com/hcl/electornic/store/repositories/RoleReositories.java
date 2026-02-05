package com.hcl.electornic.store.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hcl.electornic.store.entities.Role;

public interface RoleReositories extends JpaRepository<Role, String> {

}
