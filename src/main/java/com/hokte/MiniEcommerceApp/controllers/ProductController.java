package com.hokte.MiniEcommerceApp.controllers;

import com.hokte.MiniEcommerceApp.models.Product;
import com.hokte.MiniEcommerceApp.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ProductController {

    @Autowired
    ProductService productService;

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getProducts() {
        return new ResponseEntity<>(productService.getAllProducts(), HttpStatus.OK);
    }

    @GetMapping("/product/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable("id") int id) {
        Product product = productService.getProductById(id);
        if(product.getId() >= 0) {
            return new ResponseEntity<>(product, HttpStatus.OK);
        }else  {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/product")
    public ResponseEntity<?> addProduct(@RequestPart Product product, @RequestPart MultipartFile image) {
        try{
            Product savedProduct = productService.addOrUpdateProduct(product,image);
            return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
        }catch(IOException e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/product/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable("id") int id, @RequestPart Product product, @RequestPart MultipartFile image) {
        try{
            Product savedProduct = productService.addOrUpdateProduct(product,image);
            return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
        }catch(IOException e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/product/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam("keyword") String keyword) {
        List<Product>products = productService.searchProducts(keyword);
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    @GetMapping("/product/{id}/image")
    public ResponseEntity<byte[]> getProductImage(@PathVariable("id") int id) {
        Product product = productService.getProductById(id);
        if(product.getId() >= 0) {
            return new ResponseEntity<>(product.getImage(), HttpStatus.OK);
        }else   {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/product/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable("id") int id) {
        Product product = productService.getProductById(id);
        if(product.getId() >= 0) {
            productService.deleteProduct(id);
            return new ResponseEntity<>("Deleted", HttpStatus.OK);
        }else   {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}