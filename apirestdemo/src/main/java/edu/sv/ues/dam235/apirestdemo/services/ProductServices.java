package edu.sv.ues.dam235.apirestdemo.services;

import edu.sv.ues.dam235.apirestdemo.dtos.ProductsDTO;
import java.util.List;

public interface ProductServices {
    public List<ProductsDTO> getAllProducts();
    ProductsDTO getProductById(Integer id);
    ProductsDTO createProduct(ProductsDTO product);
    ProductsDTO updateProduct(Integer id, ProductsDTO product);
    boolean deleteProduct(Integer id);
}
