package com.testdouble.accountsreceivable.controller;

import com.testdouble.accountsreceivable.model.Service;
import com.testdouble.accountsreceivable.repository.ServiceRepository;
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
@RequestMapping("/services")
public class ServicesController {
    private final ServiceRepository services;

    public ServicesController(ServiceRepository services) {
        this.services = services;
    }

    // Only allow a trusted parameter "white list" through.
    @InitBinder("service")
    void serviceParams(WebDataBinder binder) {
        binder.setAllowedFields("name", "priceCents");
    }

    // Use callbacks to share common setup or constraints between actions.
    @ModelAttribute("service")
    Service setService(@PathVariable(required = false) Long id) {
        if (id == null) return new Service();
        return services.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Couldn't find Service with 'id'=" + id));
    }

    // GET /services
    @GetMapping
    public String index(Model model) {
        model.addAttribute("services", services.findAll());
        return "services/index";
    }

    // GET /services/1
    @GetMapping("/{id}")
    public String show() {
        return "services/show";
    }

    // GET /services/new
    @GetMapping("/new")
    public String newService() {
        return "services/new";
    }

    // GET /services/1/edit
    @GetMapping("/{id}/edit")
    public String edit() {
        return "services/edit";
    }

    // POST /services
    @PostMapping
    public String create(@Valid @ModelAttribute("service") Service service, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "services/new";
        }
        services.save(service);
        redirect.addFlashAttribute("notice", "Service was successfully created.");
        return "redirect:/services/" + service.getId();
    }

    // PATCH/PUT /services/1
    @RequestMapping(value = "/{id}", method = {RequestMethod.PUT, RequestMethod.PATCH})
    public String update(@Valid @ModelAttribute("service") Service service, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "services/edit";
        }
        services.save(service);
        redirect.addFlashAttribute("notice", "Service was successfully updated.");
        return "redirect:/services/" + service.getId();
    }

    // DELETE /services/1
    @DeleteMapping("/{id}")
    public String destroy(@ModelAttribute("service") Service service, RedirectAttributes redirect) {
        services.delete(service);
        redirect.addFlashAttribute("notice", "Service was successfully destroyed.");
        return "redirect:/services";
    }
}
