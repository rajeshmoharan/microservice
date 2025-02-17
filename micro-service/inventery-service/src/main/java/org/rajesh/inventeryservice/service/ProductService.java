package org.rajesh.inventeryservice.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.rajesh.inventeryservice.Repository.ProductRepository;
import org.rajesh.inventeryservice.dto.OrderRequestDto;
import org.rajesh.inventeryservice.dto.OrderRequestItemDto;
import org.rajesh.inventeryservice.dto.ProductDto;
import org.rajesh.inventeryservice.entity.Product;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    public List<ProductDto> getAllInventory() {
        log.info("Fetching all inventory items");
        List<Product> inventories = productRepository.findAll();
        return inventories.stream()
                .map(product -> modelMapper.map(product, ProductDto.class))
                .toList();
    }

    public ProductDto getProductById(Long id) {
        log.info("Fetching Product with ID: {}", id);
        Optional<Product> inventory = productRepository.findById(id);
        return inventory.map(item -> modelMapper.map(item, ProductDto.class))
                .orElseThrow(() -> new RuntimeException("Inventory not found"));
    }

    @Transactional
    public Double reduceStock(OrderRequestDto orderRequestDto) {
        log.info("Reducing the product quantity");
        Double totalPrice = 0.0;
        for(OrderRequestItemDto orderRequestItemDto : orderRequestDto.getItems()) {
            Long productId = orderRequestItemDto.getProductId();
            Integer quantity = orderRequestItemDto.getQuantity();

           Product product =  productRepository.findById(productId).orElseThrow(
                   () -> new RuntimeException("Product not found")
           );

           if(product.getStock() < quantity) {
               throw new RuntimeException("Product out of stock");
           }
           product.setStock(product.getStock() - quantity);
           productRepository.save(product);
           totalPrice += product.getPrice() * quantity;
        }
        return totalPrice;
    }
}
