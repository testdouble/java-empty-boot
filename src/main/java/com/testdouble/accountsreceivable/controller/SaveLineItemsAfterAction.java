package com.testdouble.accountsreceivable.controller;

import com.testdouble.accountsreceivable.model.Invoice;
import com.testdouble.accountsreceivable.repository.LineItemRepository;
import jakarta.persistence.EntityManager;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * After every invoice action except index, save the invoice's line items.
 */
@Aspect
@Component
public class SaveLineItemsAfterAction {
    private final CurrentInvoice currentInvoice;
    private final EntityManager entityManager;
    private final LineItemRepository lineItems;

    public SaveLineItemsAfterAction(CurrentInvoice currentInvoice, EntityManager entityManager, LineItemRepository lineItems) {
        this.currentInvoice = currentInvoice;
        this.entityManager = entityManager;
        this.lineItems = lineItems;
    }

    @AfterReturning("execution(public * com.testdouble.accountsreceivable.controller.InvoicesController.*(..))"
            + " && !execution(* *.index(..)) && !execution(* *.setInvoice(..))")
    public void saveLineItems() {
        Invoice invoice = currentInvoice.get();
        if (invoice == null || !entityManager.contains(invoice)) return;
        invoice.getLineItems().forEach(lineItems::save);
    }
}
