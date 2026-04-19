package br.edu.atitus.productservice.controllers;


import br.edu.atitus.productservice.dtos.ProductDTO;
import br.edu.atitus.productservice.entities.ProductEntity;
import br.edu.atitus.productservice.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("products")
public class ProductController {

    private final ProductRepository repository;

    @Value("${server.port}")
    private String port;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }


    @GetMapping("/{idproduct}")
    public ResponseEntity<ProductDTO> getProduct(@PathVariable Long idproduct, @RequestParam String targetCurrency) {

        targetCurrency = targetCurrency.toUpperCase();
        String requestedCurrency = targetCurrency;
        Double convertedPrice = null;
        String environment = "Product-service running on Port: " + port;


        ProductEntity product = repository.findById(idproduct)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));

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
