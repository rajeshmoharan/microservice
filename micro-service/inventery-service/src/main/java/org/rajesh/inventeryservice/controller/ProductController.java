package org.rajesh.inventeryservice.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.rajesh.inventeryservice.clients.OrdersFeignClient;
import org.rajesh.inventeryservice.dto.OrderRequestDto;
import org.rajesh.inventeryservice.dto.ProductDto;
import org.rajesh.inventeryservice.service.ProductService;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping(path = "/products")
public class ProductController {

    private final ProductService productService;
    private final DiscoveryClient discoveryClient;
    private final RestClient restClient;
    private final OrdersFeignClient ordersClient;


    @GetMapping("/fetchOrder")
    public String fetchOrder() {
//       ServiceInstance serviceInstance =discoveryClient.getInstances("order-service").get(0);

//       log.info("Service Instance: {}", serviceInstance);

//       return restClient.get()
//               .uri(serviceInstance.getUri()+"/orders/core/helloOrders")
//               .retrieve()
//               .body(String.class);
        return ordersClient.helloOrder();
    }

    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllInventory() {
        List<ProductDto> inventories = productService.getAllInventory();
        return ResponseEntity.ok(inventories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getInventoryById(@PathVariable Long id) {
        ProductDto inventory = productService.getProductById(id);
        return ResponseEntity.ok(inventory);
    }

    @PutMapping("reduce-stock")
    public ResponseEntity<Double> reduceStock(@RequestBody OrderRequestDto orderRequestDto) {
        Double totalPrice = productService.reduceStock(orderRequestDto);
        return ResponseEntity.ok(totalPrice);
    }
}
