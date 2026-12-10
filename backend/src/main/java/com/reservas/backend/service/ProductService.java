package com.reservas.backend.service;

import com.reservas.backend.dto.ProductRequest;
import com.reservas.backend.dto.ProductResponse;
import com.reservas.backend.entity.Product;
import com.reservas.backend.exception.ResourceNotFoundException;
import com.reservas.backend.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductService {
    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public ProductResponse create(ProductRequest request) {
        Product product = new Product(request.name(), request.price());
        return toResponse(repository.save(product));
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return repository.findById(id).map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Product " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll(String name) {
        List<Product> products = (name == null || name.isBlank())
            ? repository.findAll()
            : repository.findByNameContainingIgnoreCase(name);
        return products.stream().map(this::toResponse).toList();
    }

    public ProductResponse update(Long id, ProductRequest request) {
        Product product = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product " + id + " not found"));
        product.setName(request.name());
        product.setPrice(request.price());
        return toResponse(repository.save(product));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Product " + id + " not found");
        }
        repository.deleteById(id);
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getPrice());
    }
}
