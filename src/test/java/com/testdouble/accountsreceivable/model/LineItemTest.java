package com.testdouble.accountsreceivable.model;

import com.testdouble.accountsreceivable.repository.LineItemRepository;
import com.testdouble.accountsreceivable.support.Factories;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class LineItemTest {
    @Autowired
    Factories factories;
    @Autowired
    LineItemRepository lineItems;

    Invoice invoice;
    LineItem lineItem;

    @BeforeEach
    void setUp() {
        invoice = factories.invoice(factories.client());
        lineItem = factories.buildLineItem(invoice);
    }

    @Test
    void productAndServiceBlankRaisesAnError() {
        assertThatThrownBy(() -> lineItems.save(lineItem))
                .isInstanceOf(ConstraintViolationException.class)
                .extracting(e -> ((ConstraintViolationException) e).getConstraintViolations())
                .asInstanceOf(org.assertj.core.api.InstanceOfAssertFactories.iterable(ConstraintViolation.class))
                .extracting(ConstraintViolation::getMessage)
                .containsExactly("A line item must be either a product or a service");
    }

    @Test
    void productAndServicePresentRaisesAnError() {
        lineItem.setProduct(factories.product());
        lineItem.setService(factories.service());

        assertThatThrownBy(() -> lineItems.save(lineItem))
                .isInstanceOf(ConstraintViolationException.class)
                .extracting(e -> ((ConstraintViolationException) e).getConstraintViolations())
                .asInstanceOf(org.assertj.core.api.InstanceOfAssertFactories.iterable(ConstraintViolation.class))
                .extracting(ConstraintViolation::getMessage)
                .containsExactly("A line item can't be both a product and a service");
    }

    @Test
    void isValidToHaveAProductLineItem() {
        Product product = factories.product();
        lineItem.setProduct(product);

        lineItems.save(lineItem);

        assertThat(lineItem.getProduct()).isEqualTo(product);
    }

    @Test
    void isValidToHaveAServiceLineItem() {
        Service service = factories.service();
        lineItem.setService(service);

        lineItems.save(lineItem);

        assertThat(lineItem.getService()).isEqualTo(service);
    }
}
