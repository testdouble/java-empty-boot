package com.testdouble.accountsreceivable.repository;

import com.testdouble.accountsreceivable.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {
}
