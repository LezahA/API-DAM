package edu.sv.ues.dam235.apirestdemo.implementations;

import edu.sv.ues.dam235.apirestdemo.dtos.ProductsDTO;
import edu.sv.ues.dam235.apirestdemo.entities.Product;
import edu.sv.ues.dam235.apirestdemo.repositories.ProductRepository;
import edu.sv.ues.dam235.apirestdemo.services.ProductServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class ProductsImpl implements ProductServices {
    private final ProductRepository productRepository;

    private ProductsImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<ProductsDTO> getAllProducts() {
        List<ProductsDTO> result = new ArrayList<>();
        List<Product> items = this.productRepository.findAll();
        for (Product item : items) {
            result.add(new ProductsDTO(item.getCode(), item.getName(), item.isStatus()));
        }
        return result;
    }

    @Override
    public ProductsDTO getProductById(Integer id) {
        Optional<Product> productOpt = productRepository.findById(id);
        if (productOpt.isPresent()) {
            Product p = productOpt.get();
            return new ProductsDTO(p.getCode(), p.getName(), p.isStatus());
        }
        return null;
    }

    @Override
    public ProductsDTO createProduct(ProductsDTO product) {
        Product newProduct = new Product();
        newProduct.setName(product.getName());
        newProduct.setStatus(product.isStatus());
        Product saved = productRepository.save(newProduct);
        return new ProductsDTO(saved.getCode(), saved.getName(), saved.isStatus());
    }

    @Override
    public ProductsDTO updateProduct(Integer id, ProductsDTO product) {
        Optional<Product> productOpt = productRepository.findById(id);
        if (productOpt.isPresent()) {
            Product existing = productOpt.get();
            existing.setName(product.getName());
            existing.setStatus(product.isStatus());
            Product updated = productRepository.save(existing);
            return new ProductsDTO(updated.getCode(), updated.getName(), updated.isStatus());
        }
        return null;
    }

    @Override
    public boolean deleteProduct(Integer id) {
        Optional<Product> productOpt = productRepository.findById(id);
        if (productOpt.isPresent()) {
            productRepository.deleteById(id);
            return true;
        }
        return false;
    }
}