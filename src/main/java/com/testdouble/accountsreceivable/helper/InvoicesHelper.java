package com.testdouble.accountsreceivable.helper;

import com.testdouble.accountsreceivable.model.Invoice;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * Invoice view helpers, available to templates as ${@invoicesHelper}.
 */
@Component("invoicesHelper")
public class InvoicesHelper {
    public String toMoney(int cents) {
        if (cents == 0) return "$0.00";
        String digits = Integer.toString(cents);
        return "$" + new StringBuilder(digits).insert(digits.length() - 2, ".");
    }

    public LocalDate dueDate(Invoice invoice) {
        return LocalDate.ofInstant(invoice.getCreatedAt(), ZoneOffset.UTC).plusDays(invoice.getNetDays());
    }
}
