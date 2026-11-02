package com.testdouble.accountsreceivable.controller;

import com.testdouble.accountsreceivable.model.Client;
import com.testdouble.accountsreceivable.repository.ClientRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clients")
public class ClientsController {
    private final ClientRepository clients;

    public ClientsController(ClientRepository clients) {
        this.clients = clients;
    }

    // Only allow a trusted parameter "white list" through.
    @InitBinder("client")
    void clientParams(WebDataBinder binder) {
        binder.setAllowedFields("name", "email");
    }

    // Use callbacks to share common setup or constraints between actions.
    @ModelAttribute("client")
    Client setClient(@PathVariable(required = false) Long id) {
        if (id == null) return new Client();
        return clients.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Couldn't find Client with 'id'=" + id));
    }

    // GET /clients
    @GetMapping
    public String index(Model model) {
        model.addAttribute("clients", clients.findAll());
        return "clients/index";
    }

    // GET /clients/1
    @GetMapping("/{id}")
    public String show() {
        return "clients/show";
    }

    // GET /clients/new
    @GetMapping("/new")
    public String newClient() {
        return "clients/new";
    }

    // GET /clients/1/edit
    @GetMapping("/{id}/edit")
    public String edit() {
        return "clients/edit";
    }

    // POST /clients
    @PostMapping
    public String create(@Valid @ModelAttribute("client") Client client, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "clients/new";
        }
        clients.save(client);
        redirect.addFlashAttribute("notice", "Client was successfully created.");
        return "redirect:/clients/" + client.getId();
    }

    // PATCH/PUT /clients/1
    @RequestMapping(value = "/{id}", method = {RequestMethod.PUT, RequestMethod.PATCH})
    public String update(@Valid @ModelAttribute("client") Client client, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "clients/edit";
        }
        clients.save(client);
        redirect.addFlashAttribute("notice", "Client was successfully updated.");
        return "redirect:/clients/" + client.getId();
    }

    // DELETE /clients/1
    @DeleteMapping("/{id}")
    public String destroy(@ModelAttribute("client") Client client, RedirectAttributes redirect) {
        clients.delete(client);
        redirect.addFlashAttribute("notice", "Client was successfully destroyed.");
        return "redirect:/clients";
    }
}
