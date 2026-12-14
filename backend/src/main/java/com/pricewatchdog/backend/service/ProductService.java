package com.pricewatchdog.backend.service;

import com.pricewatchdog.backend.dto.ProductRequest;
import com.pricewatchdog.backend.dto.ProductResponse;
import com.pricewatchdog.backend.exception.ProductNotFoundException;
import com.pricewatchdog.backend.model.Product;
import com.pricewatchdog.backend.repository.ProductRepository;
import com.pricewatchdog.backend.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional()
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ProductResponse> list(Long userId){
        return productRepository.findAllByUserId(userId)
                .stream().map(ProductResponse::from).toList();
    }

    public ProductResponse create(Long userId, ProductRequest req){
        Product p = new Product();

        p.setUser(userRepository.getReferenceById(userId));
        p.setName(req.name());
        p.setUrl(req.url());
        p.setTargetPrice(req.targetPrice());

        return ProductResponse.from(productRepository.save(p));
    }

    public ProductResponse update(Long userId, Long id, ProductRequest req){
        Product p = productRepository.findByIdAndUserId(id, userId).orElseThrow(ProductNotFoundException::new);

        p.setName(req.name());


        if(!p.getUrl().equals(req.url())){
            p.setCurrentPrice(null);
            p.setLastCheckedAt(null);
        }

        p.setUrl(req.url());
        p.setTargetPrice(req.targetPrice());

        return ProductResponse.from(p);
    }

    public void delete(Long userId, Long id){
        Product p = productRepository.findByIdAndUserId(id, userId).orElseThrow(ProductNotFoundException::new);
        productRepository.delete(p);
    }
}
