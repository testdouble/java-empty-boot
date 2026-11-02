package com.testdouble.accountsreceivable.repository;

import com.testdouble.accountsreceivable.model.Invoice;
import com.testdouble.accountsreceivable.model.LineItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LineItemRepository extends JpaRepository<LineItem, Long> {
    List<LineItem> findByInvoiceAndProduct_PriceCentsNot(Invoice invoice, Integer priceCents);

    List<LineItem> findByInvoiceAndService_PriceCentsNot(Invoice invoice, Integer priceCents);
}
