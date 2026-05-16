package br.edu.atitus.productservice.controllers;


import br.edu.atitus.productservice.clients.CurrencyClient;
import br.edu.atitus.productservice.clients.CurrencyResponse;
import br.edu.atitus.productservice.dtos.ProductDTO;
import br.edu.atitus.productservice.entities.ProductEntity;
import br.edu.atitus.productservice.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import javax.swing.text.html.parser.Entity;

@RestController
@RequestMapping("products")
public class ProductController {

    private final ProductRepository repository;
    private final CurrencyClient currencyClient;

    @Value("${server.port}")
    private String port;

    public ProductController(ProductRepository repository, CurrencyClient currencyClient) {
        this.repository = repository;
        this.currencyClient = currencyClient;
    }


    @GetMapping("/{idproduct}")
    public ResponseEntity<ProductDTO> getProduct(@PathVariable Long idproduct, @RequestParam String targetCurrency) {

        targetCurrency = targetCurrency.toUpperCase();
        String requestedCurrency = targetCurrency;
        Double convertedPrice;
        String environment = "Product-service running on Port: " + port;


        ProductEntity product = repository.findById(idproduct)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));

        if (targetCurrency.equals(product.getCurrency())) {
            convertedPrice = product.getPrice();
        } else {
            CurrencyResponse currency = currencyClient.getCurrency(product.getCurrency(),targetCurrency);
            convertedPrice = currency.conversionRate() * product.getPrice();
            environment = environment + " - " + currency.environment();
        }

        ProductDTO dto = new ProductDTO(
                product.getId(),
                product.getDescription(),
                product.getBrand(),
                product.getModel(),
                product.getPrice(),
                product.getCurrency(),
                product.getStock(),
                environment,
                convertedPrice,
                requestedCurrency
        );

        return ResponseEntity.ok(dto);
    }
}
