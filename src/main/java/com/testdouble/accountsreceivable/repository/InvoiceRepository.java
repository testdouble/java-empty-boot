package com.testdouble.accountsreceivable.repository;

import com.testdouble.accountsreceivable.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
}
