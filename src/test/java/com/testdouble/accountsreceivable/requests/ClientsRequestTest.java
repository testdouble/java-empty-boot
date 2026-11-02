package com.testdouble.accountsreceivable.requests;

import com.testdouble.accountsreceivable.model.Client;
import com.testdouble.accountsreceivable.support.Factories;
import com.testdouble.accountsreceivable.support.RequestTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.util.HtmlUtils;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@RequestTest
class ClientsRequestTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    Factories factories;

    @Test
    void getClientsRendersIndex() throws Exception {
        Client firstClient = factories.client();
        Client secondClient = factories.client();

        mvc.perform(get("/clients"))
                .andExpect(status().isOk())
                .andExpect(view().name("clients/index"))
                .andExpect(content().string(containsString(HtmlUtils.htmlEscape(firstClient.getName()))))
                .andExpect(content().string(containsString(HtmlUtils.htmlEscape(secondClient.getName()))));
    }

    @Test
    void getClientsNewRendersNew() throws Exception {
        mvc.perform(get("/clients/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("clients/new"));
    }

    @Test
    void postClientsCreatesANewClient() throws Exception {
        Client newClient = factories.buildClient();

        mvc.perform(post("/clients").param("name", newClient.getName()).param("email", newClient.getEmail()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/clients/*"))
                .andExpect(flash().attribute("notice", "Client was successfully created."));
    }

    @Test
    void putClientUpdatesTheClient() throws Exception {
        Client newClient = factories.buildClient();
        Client client = factories.client();

        mvc.perform(put("/clients/" + client.getId()).param("name", newClient.getName()).param("email", newClient.getEmail()))
                .andExpect(redirectedUrl("/clients/" + client.getId()))
                .andExpect(flash().attribute("notice", "Client was successfully updated."));
    }

    @Test
    void deleteClientDestroysTheClient() throws Exception {
        Client client = factories.client();

        mvc.perform(delete("/clients/" + client.getId()))
                .andExpect(redirectedUrl("/clients"))
                .andExpect(flash().attribute("notice", "Client was successfully destroyed."));
    }
}
