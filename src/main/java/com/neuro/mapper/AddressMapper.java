package com.neuro.mapper;

import com.neuro.dto.request.address.AddressRequest;
import com.neuro.dto.request.blog.TagRequest;
import com.neuro.dto.response.address.AddressResponse;
import com.neuro.dto.response.blog.TagResponse;
import com.neuro.entity.Address;
import com.neuro.entity.Tag;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AddressMapper {

    @Mapping(target = "defaultAddress", source = "default")
    AddressResponse toAddressResponse(Address address);

    @Mapping(target = "isDefault", source = "defaultAddress")
    Address toAddress(AddressRequest addressRequest);

    @Mapping(target = "default", source = "defaultAddress")
    void updateAddress(@MappingTarget Address address, AddressRequest addressRequest);
}
