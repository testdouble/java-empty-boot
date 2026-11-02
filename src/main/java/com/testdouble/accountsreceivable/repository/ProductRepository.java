package com.testdouble.accountsreceivable.repository;

import com.testdouble.accountsreceivable.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
