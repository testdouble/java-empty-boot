package com.testdouble.accountsreceivable.requests;

import com.testdouble.accountsreceivable.model.Invoice;
import com.testdouble.accountsreceivable.model.LineItem;
import com.testdouble.accountsreceivable.model.Product;
import com.testdouble.accountsreceivable.model.Service;
import com.testdouble.accountsreceivable.repository.LineItemRepository;
import com.testdouble.accountsreceivable.support.Factories;
import com.testdouble.accountsreceivable.support.RequestTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.util.HtmlUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@RequestTest
class LineItemsRequestTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    Factories factories;
    @Autowired
    LineItemRepository lineItems;

    Service service;
    Invoice invoice;
    LineItem lineItem;

    @BeforeEach
    void setUp() {
        service = factories.service();
        invoice = factories.invoice();
        lineItem = factories.lineItem(invoice, service);
    }

    @Test
    void getLineItemsRendersIndex() throws Exception {
        mvc.perform(get("/line_items"))
                .andExpect(status().isOk())
                .andExpect(view().name("line_items/index"))
                .andExpect(content().string(containsString(HtmlUtils.htmlEscape(lineItem.getService().getName()))));
    }

    @Test
    void getLineItemsNewRendersNew() throws Exception {
        mvc.perform(get("/line_items/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("line_items/new"));
    }

    @Test
    void postLineItemsCreatesANewLineItem() throws Exception {
        Product product = factories.product();

        mvc.perform(post("/line_items")
                        .param("invoice", invoice.getId().toString())
                        .param("product", product.getId().toString())
                        .param("quantity", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/line_items/*"))
                .andExpect(flash().attribute("notice", "Line item was successfully created."));
    }

    @Test
    void postLineItemsWithNeitherProductNorServiceRendersNewWithTheError() throws Exception {
        mvc.perform(post("/line_items").param("invoice", invoice.getId().toString()).param("quantity", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("line_items/new"))
                .andExpect(content().string(containsString("1 error prohibited this line_item from being saved:")))
                .andExpect(content().string(containsString("A line item must be either a product or a service")));
    }

    @Test
    void putLineItemUpdatesTheLineItem() throws Exception {
        Service newService = factories.service();

        mvc.perform(put("/line_items/" + lineItem.getId()).param("service", newService.getId().toString()))
                .andExpect(redirectedUrl("/line_items/" + lineItem.getId()))
                .andExpect(flash().attribute("notice", "Line item was successfully updated."));

        assertThat(lineItems.findById(lineItem.getId()).orElseThrow().getService().getId()).isEqualTo(newService.getId());
    }

    @Test
    void deleteLineItemDestroysTheLineItem() throws Exception {
        mvc.perform(delete("/line_items/" + lineItem.getId()))
                .andExpect(redirectedUrl("/line_items"))
                .andExpect(flash().attribute("notice", "Line item was successfully destroyed."));
    }
}
