package com.testdouble.accountsreceivable;

import com.testdouble.accountsreceivable.model.*;
import com.testdouble.accountsreceivable.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Loads the app's seed data into an empty development database on startup,
 * so there are pre-generated invoices to look at.
 */
@Component
@ConditionalOnProperty(name = "app.seed", havingValue = "true", matchIfMissing = true)
public class Seeds implements CommandLineRunner {
    private final ClientRepository clients;
    private final ProductRepository products;
    private final ServiceRepository services;
    private final InvoiceRepository invoices;
    private final LineItemRepository lineItems;

    public Seeds(ClientRepository clients, ProductRepository products, ServiceRepository services,
                 InvoiceRepository invoices, LineItemRepository lineItems) {
        this.clients = clients;
        this.products = products;
        this.services = services;
        this.invoices = invoices;
        this.lineItems = lineItems;
    }

    @Override
    public void run(String... args) {
        if (clients.count() > 0) return;

        Client client = client("Acme inc", "ap@acme.com");

        Product productAntivirusSoftware = product("Anti-virus software", 200_00);
        Product productServerlessServers = product("Serverless servers", 1000_00);

        Service serviceProgramming = service("Programming", 80_00);
        Service serviceRefactoring = service("Refactoring", 350_00);

        Invoice invoiceBuild = invoice(client, 30, "Invoice for writing software for Acme");
        Invoice invoiceRefactor = invoice(client, 30, "Invoice for refactoring software for Acme");

        lineItem(invoiceBuild, null, serviceProgramming, null, 40, "Amber's quality programming");
        lineItem(invoiceBuild, null, serviceProgramming, 40_00, 40, "Justin's discount programming");
        lineItem(invoiceBuild, productServerlessServers, null, null, 20, "Enough serverless hardware to achieve web-scale");
        lineItem(invoiceRefactor, null, serviceRefactoring, null, 40, "Megan fixing previous discount programming");
        lineItem(invoiceRefactor, productAntivirusSoftware, null, null, 1, "Anti-virus software subscription");
    }

    private Client client(String name, String email) {
        Client client = new Client();
        client.setName(name);
        client.setEmail(email);
        return clients.save(client);
    }

    private Product product(String name, int priceCents) {
        Product product = new Product();
        product.setName(name);
        product.setPriceCents(priceCents);
        return products.save(product);
    }

    private Service service(String name, int priceCents) {
        Service service = new Service();
        service.setName(name);
        service.setPriceCents(priceCents);
        return services.save(service);
    }

    private Invoice invoice(Client client, int netDays, String note) {
        Invoice invoice = new Invoice();
        invoice.setClient(client);
        invoice.setNetDays(netDays);
        invoice.setNote(note);
        return invoices.save(invoice);
    }

    private void lineItem(Invoice invoice, Product product, Service service, Integer priceOverrideCents,
                          int quantity, String description) {
        LineItem lineItem = new LineItem();
        lineItem.setInvoice(invoice);
        lineItem.setProduct(product);
        lineItem.setService(service);
        lineItem.setPriceOverrideCents(priceOverrideCents);
        lineItem.setQuantity(quantity);
        lineItem.setDescription(description);
        lineItems.save(lineItem);
    }
}
