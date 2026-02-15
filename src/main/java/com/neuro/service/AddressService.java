package com.neuro.
        service;

import com.neuro.dto.request.address.AddressRequest;
import com.neuro.dto.request.blog.TagRequest;
import com.neuro.dto.response.address.AddressResponse;
import com.neuro.dto.response.blog.TagResponse;
import com.neuro.entity.Address;
import com.neuro.entity.Tag;
import com.neuro.entity.User;
import com.neuro.exception.AppException;
import com.neuro.exception.ErrorCode;
import com.neuro.exception.InValidErrorCode;
import com.neuro.mapper.AddressMapper;
import com.neuro.mapper.TagMapper;
import com.neuro.repository.AddressRepository;
import com.neuro.repository.TagRepository;
import com.neuro.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AddressService {

    AddressRepository addressRepository;
    AddressMapper addressMapper;
    UserRepository userRepository;


    public List<AddressResponse> getMyAddresses (int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        var context = SecurityContextHolder.getContext();
        String id = context.getAuthentication().getName();
        List<Address> addresses = addressRepository.findByUserUserIdAndIsDeletedFalse(id,pageable);
        System.out.println(addresses.get(0).isDefault());

        return addresses.stream()
                .map(addressMapper::toAddressResponse)
                .collect(Collectors.toList());
    }


    public AddressResponse getAddressById (int addressId) {
        var context = SecurityContextHolder.getContext();
        String id = context.getAuthentication().getName();
        Address address = addressRepository.findByUserUserIdAndAddressIdAndIsDeletedFalse(id,addressId).orElseThrow(() -> new AppException(InValidErrorCode.NOT_FOUND));
        return addressMapper.toAddressResponse(address);
    }

    public AddressResponse getAddressDefault () {
        var context = SecurityContextHolder.getContext();
        String id = context.getAuthentication().getName();
        Address address = addressRepository.findByUserUserIdAndIsDefaultTrue(id).orElseThrow(() -> new AppException(InValidErrorCode.NOT_FOUND));
        return addressMapper.toAddressResponse(address);
    }


    public AddressResponse addAddress (AddressRequest addressRequest) {
        Address address = addressMapper.toAddress(addressRequest);

        var context = SecurityContextHolder.getContext();
        String id = context.getAuthentication().getName();
        User user = userRepository.findById(id).orElseThrow(() -> new AppException(InValidErrorCode.NOT_FOUND));

        if (addressRequest.isDefaultAddress()) {
            Address addressIsDefault = addressRepository.findByUserUserIdAndIsDefaultTrue(id).orElse(null);
            if (addressIsDefault != null) {
                addressIsDefault.setDefault(false);
                addressRepository.save(addressIsDefault);
            }
        }

        address.setUser(user);
        address.setDeleted(false);
        address = addressRepository.save(address);
        return addressMapper.toAddressResponse(address);
    }


    public AddressResponse updateAddress (int id, AddressRequest addressRequest) {
        var context = SecurityContextHolder.getContext();
        String idUser = context.getAuthentication().getName();
        Address address = addressRepository.findByUserUserIdAndAddressIdAndIsDeletedFalse(idUser, id ).orElseThrow(() -> new AppException(InValidErrorCode.NOT_FOUND));

        addressMapper.updateAddress(address, addressRequest);

        if (addressRequest.isDefaultAddress()) {
            Address addressIsDefault = addressRepository.findByUserUserIdAndIsDefaultTrue(idUser).orElse(null);
            if (addressIsDefault != null) {
                addressIsDefault.setDefault(false);
                addressRepository.save(addressIsDefault);
            }
        }

        addressRepository.save(address);
        return addressMapper.toAddressResponse(address);
    }


    public String deleteAddress (int id) {
        var context = SecurityContextHolder.getContext();
        String idUser = context.getAuthentication().getName();
        Address address = addressRepository.findByUserUserIdAndAddressIdAndIsDeletedFalse(idUser,id ).orElseThrow(() -> new AppException(InValidErrorCode.NOT_FOUND));
        address.setDeleted(true);
        address.setDefault(false);
        addressRepository.save(address);
        return "Deleted address successfully";
    }



}
