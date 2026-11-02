package com.testdouble.accountsreceivable.controller;

import com.testdouble.accountsreceivable.model.Product;
import com.testdouble.accountsreceivable.repository.ProductRepository;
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
@RequestMapping("/products")
public class ProductsController {
    private final ProductRepository products;

    public ProductsController(ProductRepository products) {
        this.products = products;
    }

    // Only allow a trusted parameter "white list" through.
    @InitBinder("product")
    void productParams(WebDataBinder binder) {
        binder.setAllowedFields("name", "priceCents");
    }

    // Use callbacks to share common setup or constraints between actions.
    @ModelAttribute("product")
    Product setProduct(@PathVariable(required = false) Long id) {
        if (id == null) return new Product();
        return products.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Couldn't find Product with 'id'=" + id));
    }

    // GET /products
    @GetMapping
    public String index(Model model) {
        model.addAttribute("products", products.findAll());
        return "products/index";
    }

    // GET /products/1
    @GetMapping("/{id}")
    public String show() {
        return "products/show";
    }

    // GET /products/new
    @GetMapping("/new")
    public String newProduct() {
        return "products/new";
    }

    // GET /products/1/edit
    @GetMapping("/{id}/edit")
    public String edit() {
        return "products/edit";
    }

    // POST /products
    @PostMapping
    public String create(@Valid @ModelAttribute("product") Product product, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "products/new";
        }
        products.save(product);
        redirect.addFlashAttribute("notice", "Product was successfully created.");
        return "redirect:/products/" + product.getId();
    }

    // PATCH/PUT /products/1
    @RequestMapping(value = "/{id}", method = {RequestMethod.PUT, RequestMethod.PATCH})
    public String update(@Valid @ModelAttribute("product") Product product, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "products/edit";
        }
        products.save(product);
        redirect.addFlashAttribute("notice", "Product was successfully updated.");
        return "redirect:/products/" + product.getId();
    }

    // DELETE /products/1
    @DeleteMapping("/{id}")
    public String destroy(@ModelAttribute("product") Product product, RedirectAttributes redirect) {
        products.delete(product);
        redirect.addFlashAttribute("notice", "Product was successfully destroyed.");
        return "redirect:/products";
    }
}
