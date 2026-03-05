package com.shopnow.service;

import com.shopnow.entity.Address;
import com.shopnow.entity.User;
import com.shopnow.repository.AddressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AddressService {
    private final AddressRepository addressRepository;

    public Address addAddress(User user, String type, String fullName, String phone, String email,
            String streetAddress, String city, String state, String zipCode, String country, Boolean isDefault) {
        if (isDefault) {
            List<Address> existingAddresses = addressRepository.findByUserId(user.getId());
            existingAddresses.forEach(a -> a.setIsDefault(false));
            addressRepository.saveAll(existingAddresses);
        }

        Address address = new Address();
        address.setUser(user);
        address.setType(type);
        address.setFullName(fullName);
        address.setPhone(phone);
        address.setEmail(email);
        address.setStreetAddress(streetAddress);
        address.setCity(city);
        address.setState(state);
        address.setZipCode(zipCode);
        address.setCountry(country);
        address.setIsDefault(isDefault);
        return addressRepository.save(address);
    }

    public Address updateAddress(Long addressId, String fullName, String phone, String email,
            String streetAddress, String city, String state, String zipCode, String country) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        address.setFullName(fullName);
        address.setPhone(phone);
        address.setEmail(email);
        address.setStreetAddress(streetAddress);
        address.setCity(city);
        address.setState(state);
        address.setZipCode(zipCode);
        address.setCountry(country);
        return addressRepository.save(address);
    }

    public Address setDefaultAddress(Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        List<Address> userAddresses = addressRepository.findByUserId(address.getUser().getId());
        userAddresses.forEach(a -> a.setIsDefault(false));
        address.setIsDefault(true);
        addressRepository.saveAll(userAddresses);
        return address;
    }

    public List<Address> getUserAddresses(Long userId) {
        return addressRepository.findByUserId(userId);
    }

    public Address getDefaultAddress(Long userId) {
        return addressRepository.findByUserIdAndIsDefaultTrue(userId)
                .orElseThrow(() -> new RuntimeException("No default address found"));
    }

    public void deleteAddress(Long addressId) {
        addressRepository.deleteById(addressId);
    }

    public Address getAddressById(Long addressId) {
        return addressRepository.findById(addressId).orElseThrow(() -> new RuntimeException("Address not found"));
    }

    public Page<Address> getUserAddressesPaginated(Long userId, Pageable pageable) {
        return addressRepository.findByUserId(userId, pageable);
    }
}
