package com.testdouble.accountsreceivable.controller;

import com.testdouble.accountsreceivable.model.Invoice;
import com.testdouble.accountsreceivable.model.LineItem;
import com.testdouble.accountsreceivable.repository.InvoiceRepository;
import com.testdouble.accountsreceivable.repository.LineItemRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Controller
@RequestMapping("/invoices")
public class InvoicesController {
    private final InvoiceRepository invoices;
    private final LineItemRepository lineItemRepository;
    private final CurrentInvoice currentInvoice;

    public InvoicesController(InvoiceRepository invoices, LineItemRepository lineItemRepository, CurrentInvoice currentInvoice) {
        this.invoices = invoices;
        this.lineItemRepository = lineItemRepository;
        this.currentInvoice = currentInvoice;
    }

    @InitBinder("invoice")
    void invoiceParams(WebDataBinder binder) {
        binder.setAllowedFields("client", "netDays", "note");
    }

    @ModelAttribute("invoice")
    Invoice setInvoice(@PathVariable(required = false) Long id) {
        Invoice invoice = id == null ? new Invoice() : invoices.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Couldn't find Invoice with 'id'=" + id));
        currentInvoice.set(invoice);
        return invoice;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("invoices", invoices.findAll());
        return "invoices/index";
    }

    @GetMapping("/{id}")
    public String show(@ModelAttribute("invoice") Invoice invoice, Model model) {
        model.addAttribute("client", invoice.getClient());

        Map<String, List<LineItem>> lineItems = Stream.concat(
                lineItemRepository.findByInvoiceAndProduct_PriceCentsNot(invoice, 0).stream(),
                lineItemRepository.findByInvoiceAndService_PriceCentsNot(invoice, 0).stream()
        ).collect(Collectors.groupingBy(lineItem -> lineItem.getService() != null ? "service" : "product",
                LinkedHashMap::new, Collectors.toList()));
        model.addAttribute("lineItems", lineItems);

        int total = lineItems.values().stream().flatMap(List::stream).map(lineItem -> {
            Integer priceCents = lineItem.getPriceOverrideCents() != null ? lineItem.getPriceOverrideCents()
                    : lineItem.getProduct() != null ? lineItem.getProduct().getPriceCents()
                    : lineItem.getService() != null ? lineItem.getService().getPriceCents()
                    : null;
            return new Integer[]{priceCents, lineItem.getQuantity()};
        }).mapToInt(priceCentsAndQuantity -> priceCentsAndQuantity[0] * priceCentsAndQuantity[1]).sum();
        model.addAttribute("total", total);

        return "invoices/show";
    }

    @GetMapping("/new")
    public String newInvoice() {
        return "invoices/new";
    }

    @GetMapping("/{id}/edit")
    public String edit() {
        return "invoices/edit";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("invoice") Invoice invoice, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "invoices/new";
        }
        invoices.save(invoice);
        redirect.addFlashAttribute("notice", "Invoice was successfully created.");
        return "redirect:/invoices/" + invoice.getId();
    }

    @RequestMapping(value = "/{id}", method = {RequestMethod.PUT, RequestMethod.PATCH})
    public String update(@Valid @ModelAttribute("invoice") Invoice invoice, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "invoices/edit";
        }
        invoices.save(invoice);
        redirect.addFlashAttribute("notice", "Invoice was successfully updated.");
        return "redirect:/invoices/" + invoice.getId();
    }

    @DeleteMapping("/{id}")
    public String destroy(@ModelAttribute("invoice") Invoice invoice, RedirectAttributes redirect) {
        invoices.delete(invoice);
        redirect.addFlashAttribute("notice", "Invoice was successfully destroyed.");
        return "redirect:/invoices";
    }
}
