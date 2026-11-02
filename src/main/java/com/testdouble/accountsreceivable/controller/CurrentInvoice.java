package com.testdouble.accountsreceivable.controller;

import com.testdouble.accountsreceivable.model.Invoice;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

/**
 * The invoice the current request is working on, shared between the
 * controller's actions and the after-action callback.
 */
@Component
@RequestScope
public class CurrentInvoice {
    private Invoice invoice;

    public Invoice get() { return invoice; }
    public void set(Invoice invoice) { this.invoice = invoice; }
}
