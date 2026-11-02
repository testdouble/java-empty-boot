package com.testdouble.accountsreceivable.repository;

import com.testdouble.accountsreceivable.model.Service;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceRepository extends JpaRepository<Service, Long> {
}
