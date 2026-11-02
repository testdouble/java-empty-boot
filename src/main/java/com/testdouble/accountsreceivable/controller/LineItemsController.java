package com.testdouble.accountsreceivable.controller;

import com.testdouble.accountsreceivable.model.LineItem;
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

@Controller
@RequestMapping("/line_items")
public class LineItemsController {
    private final LineItemRepository lineItems;

    public LineItemsController(LineItemRepository lineItems) {
        this.lineItems = lineItems;
    }

    // Only allow a trusted parameter "white list" through.
    @InitBinder("lineItem")
    void lineItemParams(WebDataBinder binder) {
        binder.setAllowedFields("invoice", "product", "service", "priceOverrideCents", "quantity", "description");
    }

    // Use callbacks to share common setup or constraints between actions.
    @ModelAttribute("lineItem")
    LineItem setLineItem(@PathVariable(required = false) Long id) {
        if (id == null) return new LineItem();
        return lineItems.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Couldn't find LineItem with 'id'=" + id));
    }

    // GET /line_items
    @GetMapping
    public String index(Model model) {
        model.addAttribute("lineItems", lineItems.findAll());
        return "line_items/index";
    }

    // GET /line_items/1
    @GetMapping("/{id}")
    public String show() {
        return "line_items/show";
    }

    // GET /line_items/new
    @GetMapping("/new")
    public String newLineItem() {
        return "line_items/new";
    }

    // GET /line_items/1/edit
    @GetMapping("/{id}/edit")
    public String edit() {
        return "line_items/edit";
    }

    // POST /line_items
    @PostMapping
    public String create(@Valid @ModelAttribute("lineItem") LineItem lineItem, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "line_items/new";
        }
        lineItems.save(lineItem);
        redirect.addFlashAttribute("notice", "Line item was successfully created.");
        return "redirect:/line_items/" + lineItem.getId();
    }

    // PATCH/PUT /line_items/1
    @RequestMapping(value = "/{id}", method = {RequestMethod.PUT, RequestMethod.PATCH})
    public String update(@Valid @ModelAttribute("lineItem") LineItem lineItem, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "line_items/edit";
        }
        lineItems.save(lineItem);
        redirect.addFlashAttribute("notice", "Line item was successfully updated.");
        return "redirect:/line_items/" + lineItem.getId();
    }

    // DELETE /line_items/1
    @DeleteMapping("/{id}")
    public String destroy(@ModelAttribute("lineItem") LineItem lineItem, RedirectAttributes redirect) {
        lineItems.delete(lineItem);
        redirect.addFlashAttribute("notice", "Line item was successfully destroyed.");
        return "redirect:/line_items";
    }
}
