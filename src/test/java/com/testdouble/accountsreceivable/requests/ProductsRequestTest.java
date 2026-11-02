package com.testdouble.accountsreceivable.requests;

import com.testdouble.accountsreceivable.model.Product;
import com.testdouble.accountsreceivable.repository.ProductRepository;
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
class ProductsRequestTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    Factories factories;
    @Autowired
    ProductRepository products;

    Product firstProduct;
    Product secondProduct;

    @BeforeEach
    void setUp() {
        firstProduct = factories.product();
        secondProduct = factories.product();
    }

    @Test
    void getProductsRendersIndex() throws Exception {
        mvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/index"))
                .andExpect(content().string(containsString(HtmlUtils.htmlEscape(firstProduct.getName()))))
                .andExpect(content().string(containsString(HtmlUtils.htmlEscape(secondProduct.getName()))));
    }

    @Test
    void getProductsNewRendersNew() throws Exception {
        mvc.perform(get("/products/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/new"));
    }

    @Test
    void postProductsCreatesANewProduct() throws Exception {
        Product newProduct = factories.buildProduct();

        mvc.perform(post("/products").param("name", newProduct.getName()).param("priceCents", newProduct.getPriceCents().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/products/*"))
                .andExpect(flash().attribute("notice", "Product was successfully created."));
    }

    @Test
    void putProductUpdatesTheProduct() throws Exception {
        mvc.perform(put("/products/" + firstProduct.getId()).param("priceCents", "100"))
                .andExpect(redirectedUrl("/products/" + firstProduct.getId()))
                .andExpect(flash().attribute("notice", "Product was successfully updated."));

        assertThat(products.findById(firstProduct.getId()).orElseThrow().getPriceCents()).isEqualTo(100);
    }

    @Test
    void deleteProductDestroysTheProduct() throws Exception {
        mvc.perform(delete("/products/" + firstProduct.getId()))
                .andExpect(redirectedUrl("/products"))
                .andExpect(flash().attribute("notice", "Product was successfully destroyed."));
    }
}
