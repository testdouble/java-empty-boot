package com.testdouble.accountsreceivable.requests;

import com.testdouble.accountsreceivable.model.Client;
import com.testdouble.accountsreceivable.model.Invoice;
import com.testdouble.accountsreceivable.model.Service;
import com.testdouble.accountsreceivable.repository.InvoiceRepository;
import com.testdouble.accountsreceivable.support.Factories;
import com.testdouble.accountsreceivable.support.RequestTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@RequestTest
class InvoicesRequestTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    Factories factories;
    @Autowired
    InvoiceRepository invoices;

    String clientName = "GotHub";
    String serviceName = "Consulting Services";
    Service service;
    Client client;

    @BeforeEach
    void setUp() {
        service = factories.service(serviceName);
        client = factories.client(clientName);
    }

    Invoice invoiceWithLineItem() {
        Invoice invoice = factories.invoice(client);
        factories.lineItem(invoice, service);
        return invoice;
    }

    @Test
    void getInvoicesRendersIndex() throws Exception {
        invoiceWithLineItem();
        invoiceWithLineItem();

        mvc.perform(get("/invoices"))
                .andExpect(status().isOk())
                .andExpect(view().name("invoices/index"))
                .andExpect(content().string(containsString(clientName)));
    }

    @Test
    void getInvoiceRendersShow() throws Exception {
        Invoice invoice = invoiceWithLineItem();

        mvc.perform(get("/invoices/" + invoice.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("invoices/show"))
                .andExpect(content().string(containsString(clientName)))
                .andExpect(content().string(containsString(serviceName)));
    }

    @Test
    void getInvoicesNewRendersNew() throws Exception {
        mvc.perform(get("/invoices/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("invoices/new"));
    }

    @Test
    void postInvoicesCreatesANewInvoice() throws Exception {
        mvc.perform(post("/invoices").param("name", "Brand New Invoice").param("client", client.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/invoices/*"))
                .andExpect(flash().attribute("notice", "Invoice was successfully created."));

        assertThat(invoices.count()).isEqualTo(1);
    }

    @Test
    void putInvoiceUpdatesTheInvoice() throws Exception {
        Invoice invoice = invoiceWithLineItem();
        Client newClient = factories.client();

        mvc.perform(put("/invoices/" + invoice.getId()).param("client", newClient.getId().toString()))
                .andExpect(redirectedUrl("/invoices/" + invoice.getId()))
                .andExpect(flash().attribute("notice", "Invoice was successfully updated."));

        assertThat(invoices.findById(invoice.getId()).orElseThrow().getClient().getId()).isEqualTo(newClient.getId());
    }

    @Test
    void deleteInvoiceDestroysTheInvoice() throws Exception {
        Invoice invoice = invoiceWithLineItem();

        mvc.perform(delete("/invoices/" + invoice.getId()))
                .andExpect(redirectedUrl("/invoices"))
                .andExpect(flash().attribute("notice", "Invoice was successfully destroyed."));

        assertThat(invoices.existsById(invoice.getId())).isFalse();
    }
}
