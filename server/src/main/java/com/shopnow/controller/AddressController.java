package com.shopnow.controller;

import com.shopnow.dto.AddressRequestDTO;
import com.shopnow.dto.response.ApiResponse;
import com.shopnow.entity.Address;
import com.shopnow.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AddressController {
    private final AddressService addressService;

    @PostMapping
    public ResponseEntity<ApiResponse<Address>> addAddress(@Valid @RequestBody AddressRequestDTO addressRequest) {
        Address address = addressService.addAddress(
                null,
                addressRequest.getType(),
                addressRequest.getFullName(),
                addressRequest.getPhone(),
                addressRequest.getEmail(),
                addressRequest.getStreetAddress(),
                addressRequest.getCity(),
                addressRequest.getState(),
                addressRequest.getZipCode(),
                addressRequest.getCountry(),
                addressRequest.getIsDefault());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(address, "Address added successfully", true));
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<ApiResponse<Address>> updateAddress(@PathVariable Long addressId,
            @Valid @RequestBody AddressRequestDTO addressRequest) {
        Address address = addressService.updateAddress(
                addressId,
                addressRequest.getFullName(),
                addressRequest.getPhone(),
                addressRequest.getEmail(),
                addressRequest.getStreetAddress(),
                addressRequest.getCity(),
                addressRequest.getState(),
                addressRequest.getZipCode(),
                addressRequest.getCountry());
        return ResponseEntity.ok(new ApiResponse<>(address, "Address updated successfully", true));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<Address>>> getMyAddresses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Address> addresses = addressService.getUserAddressesPaginated(1L, pageable);
        return ResponseEntity.ok(new ApiResponse<>(addresses, "Addresses fetched successfully", true));
    }

    @GetMapping("/default")
    public ResponseEntity<ApiResponse<Address>> getDefaultAddress() {
        Address address = addressService.getDefaultAddress(1L);
        return ResponseEntity.ok(new ApiResponse<>(address, "Default address fetched", true));
    }

    @PutMapping("/{addressId}/set-default")
    public ResponseEntity<ApiResponse<Address>> setDefaultAddress(@PathVariable Long addressId) {
        Address address = addressService.setDefaultAddress(addressId);
        return ResponseEntity.ok(new ApiResponse<>(address, "Default address set successfully", true));
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<ApiResponse<String>> deleteAddress(@PathVariable Long addressId) {
        addressService.deleteAddress(addressId);
        return ResponseEntity.ok(new ApiResponse<>(null, "Address deleted successfully", true));
    }
}
