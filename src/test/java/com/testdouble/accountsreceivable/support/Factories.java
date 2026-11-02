package com.testdouble.accountsreceivable.support;

import com.testdouble.accountsreceivable.model.*;
import com.testdouble.accountsreceivable.repository.*;
import net.datafaker.Faker;
import org.springframework.stereotype.Component;

/**
 * Test data builders. build* returns an unsaved record; the plain names save it.
 */
@Component
public class Factories {
    private final Faker faker = new Faker();
    private final ClientRepository clients;
    private final ProductRepository products;
    private final ServiceRepository services;
    private final InvoiceRepository invoices;
    private final LineItemRepository lineItems;

    public Factories(ClientRepository clients, ProductRepository products, ServiceRepository services,
                     InvoiceRepository invoices, LineItemRepository lineItems) {
        this.clients = clients;
        this.products = products;
        this.services = services;
        this.invoices = invoices;
        this.lineItems = lineItems;
    }

    public Client buildClient() {
        Client client = new Client();
        client.setName(faker.name().fullName());
        client.setEmail(faker.internet().emailAddress());
        return client;
    }

    public Client client() {
        return clients.save(buildClient());
    }

    public Client client(String name) {
        Client client = buildClient();
        client.setName(name);
        return clients.save(client);
    }

    public Product buildProduct() {
        Product product = new Product();
        product.setName(faker.hacker().adjective());
        product.setPriceCents(faker.number().numberBetween(1000, 9999));
        return product;
    }

    public Product product() {
        return products.save(buildProduct());
    }

    public Service buildService() {
        Service service = new Service();
        service.setName(faker.name().fullName());
        service.setPriceCents(faker.number().numberBetween(1000, 9999));
        return service;
    }

    public Service service() {
        return services.save(buildService());
    }

    public Service service(String name) {
        Service service = buildService();
        service.setName(name);
        return services.save(service);
    }

    public Invoice buildInvoice(Client client) {
        Invoice invoice = new Invoice();
        invoice.setClient(client);
        invoice.setNetDays(30);
        invoice.setNote(faker.lorem().sentence());
        return invoice;
    }

    public Invoice invoice(Client client) {
        return invoices.save(buildInvoice(client));
    }

    public Invoice invoice() {
        return invoice(client());
    }

    public LineItem buildLineItem(Invoice invoice) {
        LineItem lineItem = new LineItem();
        lineItem.setInvoice(invoice);
        invoice.getLineItems().add(lineItem);
        lineItem.setQuantity(faker.number().numberBetween(1, 40));
        lineItem.setDescription(faker.lorem().sentence());
        return lineItem;
    }

    public LineItem lineItem(Invoice invoice, Service service) {
        LineItem lineItem = buildLineItem(invoice);
        lineItem.setService(service);
        return lineItems.save(lineItem);
    }

    public LineItem lineItem(Invoice invoice, Product product) {
        LineItem lineItem = buildLineItem(invoice);
        lineItem.setProduct(product);
        return lineItems.save(lineItem);
    }
}
