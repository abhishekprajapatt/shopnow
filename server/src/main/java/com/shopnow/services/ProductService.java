package com.shopnow.service;

import com.shopnow.dto.ProductDTO;
import com.shopnow.entity.Product;
import com.shopnow.entity.User;
import com.shopnow.exception.ResourceNotFoundException;
import com.shopnow.exception.UnauthorizedException;
import com.shopnow.exception.ErrorCodes;
import com.shopnow.repository.ProductRepository;
import com.shopnow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Cacheable(value = "products", key = "#pageable.pageNumber + '-' + #pageable.pageSize")
    public Page<ProductDTO> getAllProducts(Pageable pageable) {
        log.debug("Fetching all products - page: {}", pageable.getPageNumber());
        return productRepository.findByIsActiveTrue(pageable)
                .map(this::convertToDTO);
    }

    @Cacheable(value = "products_category", key = "#category + '-' + #pageable.pageNumber")
    public Page<ProductDTO> getProductsByCategory(String category, Pageable pageable) {
        log.debug("Fetching products by category: {}", category);
        return productRepository.findByCategory(category, pageable)
                .map(this::convertToDTO);
    }

    @Cacheable(value = "products_search", key = "#keyword + '-' + #pageable.pageNumber")
    public Page<ProductDTO> searchProducts(String keyword, Pageable pageable) {
        log.debug("Searching products with keyword: {}", keyword);
        return productRepository.searchProducts(keyword, pageable)
                .map(this::convertToDTO);
    }

    public Page<ProductDTO> getProductsBySeller(Long sellerId, Pageable pageable) {
        log.debug("Fetching products for seller: {}", sellerId);
        return productRepository.findBySellerIdAndIsActiveTrue(sellerId, pageable)
                .map(this::convertToDTO);
    }

    @Cacheable(value = "product_detail", key = "#id")
    public ProductDTO getProductById(Long id) {
        log.debug("Fetching product: {}", id);
        return productRepository.findByIdAndIsActiveTrue(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCodes.PRODUCT_NOT_FOUND,
                        "Product not found with ID: " + id));
    }

    @CacheEvict(value = { "products", "products_category", "products_search" }, allEntries = true)
    public ProductDTO createProduct(Long sellerId, ProductDTO productDTO) {
        log.info("Creating product for seller: {}", sellerId);
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCodes.USER_NOT_FOUND,
                        "Seller not found with ID: " + sellerId));

        Product product = modelMapper.map(productDTO, Product.class);
        product.setSeller(seller);
        product.setIsActive(true);
        product.setRating(0.0);
        product.setReviews(0);
        product.setTotalSales(0L);

        Product saved = productRepository.save(product);
        log.info("Product created successfully with ID: {}", saved.getId());
        return convertToDTO(saved);
    }

    @CacheEvict(value = { "products", "products_category", "products_search", "product_detail" }, allEntries = true)
    public ProductDTO updateProduct(Long productId, Long sellerId, ProductDTO productDTO) {
        log.info("Updating product: {}", productId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCodes.PRODUCT_NOT_FOUND,
                        "Product not found with ID: " + productId));

        if (!product.getSeller().getId().equals(sellerId)) {
            log.warn("Unauthorized update attempt for product: {} by seller: {}", productId, sellerId);
            throw new UnauthorizedException(ErrorCodes.UNAUTHORIZED, "You are not authorized to update this product");
        }

        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice() != null ? new BigDecimal(productDTO.getPrice()) : BigDecimal.ZERO);
        product.setDiscount(
                productDTO.getDiscount() != null ? new BigDecimal(productDTO.getDiscount()) : BigDecimal.ZERO);
        product.setCategory(productDTO.getCategory());
        product.setImage(productDTO.getImage());
        product.setStock(productDTO.getStock());

        Product updated = productRepository.save(product);
        log.info("Product updated successfully: {}", productId);
        return convertToDTO(updated);
    }

    @CacheEvict(value = { "products", "products_category", "products_search", "product_detail" }, allEntries = true)
    public void deleteProduct(Long productId, Long sellerId) {
        log.info("Deleting product: {}", productId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCodes.PRODUCT_NOT_FOUND,
                        "Product not found with ID: " + productId));

        if (!product.getSeller().getId().equals(sellerId)) {
            log.warn("Unauthorized delete attempt for product: {} by seller: {}", productId, sellerId);
            throw new UnauthorizedException(ErrorCodes.UNAUTHORIZED, "You are not authorized to delete this product");
        }

        product.setIsActive(false);
        productRepository.save(product);
        log.info("Product deleted successfully: {}", productId);
    }

    @CacheEvict(value = { "product_detail", "products" }, allEntries = true)
    public ProductDTO incrementProductSales(Long productId, Integer quantity) {
        log.debug("Incrementing sales for product: {}, quantity: {}", productId, quantity);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCodes.PRODUCT_NOT_FOUND,
                        "Product not found with ID: " + productId));

        if (product.getStock() < quantity) {
            log.warn("Insufficient stock for product: {}", productId);
            throw new IllegalArgumentException("Insufficient stock for product");
        }

        product.setTotalSales(product.getTotalSales() + quantity);
        product.setStock(product.getStock() - quantity);

        Product updated = productRepository.save(product);
        return convertToDTO(updated);
    }

    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = modelMapper.map(product, ProductDTO.class);
        if (product.getSeller() != null) {
            dto.setSellerId(product.getSeller().getId());
        }
        return dto;
    }
}
