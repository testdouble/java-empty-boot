package com.testdouble.accountsreceivable.model;

import com.testdouble.accountsreceivable.support.Factories;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class InvoiceTest {
    @Autowired
    Factories factories;

    @Test
    void hasAClientAssociation() {
        Client client = factories.client();
        Invoice invoice = factories.invoice(client);

        assertThat(invoice.getClient().getId()).isEqualTo(client.getId());
    }
}
