package com.ngaca.webdev2.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ngaca.webdev2.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {}