package com.testdouble.accountsreceivable.requests;

import com.testdouble.accountsreceivable.model.Service;
import com.testdouble.accountsreceivable.repository.ServiceRepository;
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
class ServicesRequestTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    Factories factories;
    @Autowired
    ServiceRepository services;

    Service firstService;
    Service secondService;

    @BeforeEach
    void setUp() {
        firstService = factories.service();
        secondService = factories.service();
    }

    @Test
    void getServicesRendersIndex() throws Exception {
        mvc.perform(get("/services"))
                .andExpect(status().isOk())
                .andExpect(view().name("services/index"))
                .andExpect(content().string(containsString(HtmlUtils.htmlEscape(firstService.getName()))))
                .andExpect(content().string(containsString(HtmlUtils.htmlEscape(secondService.getName()))));
    }

    @Test
    void getServicesNewRendersNew() throws Exception {
        mvc.perform(get("/services/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("services/new"));
    }

    @Test
    void postServicesCreatesANewService() throws Exception {
        Service newService = factories.buildService();

        mvc.perform(post("/services").param("name", newService.getName()).param("priceCents", newService.getPriceCents().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/services/*"))
                .andExpect(flash().attribute("notice", "Service was successfully created."));
    }

    @Test
    void putServiceUpdatesTheService() throws Exception {
        mvc.perform(put("/services/" + firstService.getId()).param("priceCents", "100"))
                .andExpect(redirectedUrl("/services/" + firstService.getId()))
                .andExpect(flash().attribute("notice", "Service was successfully updated."));

        assertThat(services.findById(firstService.getId()).orElseThrow().getPriceCents()).isEqualTo(100);
    }

    @Test
    void deleteServiceDestroysTheService() throws Exception {
        mvc.perform(delete("/services/" + firstService.getId()))
                .andExpect(redirectedUrl("/services"))
                .andExpect(flash().attribute("notice", "Service was successfully destroyed."));
    }
}
