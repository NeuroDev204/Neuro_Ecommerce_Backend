package com.neuro.controller;

import com.neuro.dto.request.address.AddressRequest;
import com.neuro.dto.request.blog.TagRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.address.AddressResponse;
import com.neuro.dto.response.blog.TagResponse;
import com.neuro.service.AddressService;
import com.neuro.service.TagService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/address")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AddressController {

    AddressService addressService;

    @GetMapping
    public ApiResponse<List<AddressResponse>> getMyAddresses (
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return  ApiResponse.<List<AddressResponse>>builder()
                .result(addressService.getMyAddresses(page, size))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<AddressResponse> getAddressById (
            @PathVariable int id
    ) {
        return  ApiResponse.<AddressResponse>builder()
                .result(addressService.getAddressById(id))
                .build();
    }

    @GetMapping("/default")
    public ApiResponse<AddressResponse> getAddressDefault () {
        return  ApiResponse.<AddressResponse>builder()
                .result(addressService.getAddressDefault())
                .build();
    }

    @PostMapping
    public ApiResponse<AddressResponse> addAddress (@RequestBody @Valid AddressRequest addressRequest) {
        return ApiResponse.<AddressResponse>builder()
                .result(addressService.addAddress(addressRequest))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<AddressResponse> updateTag (@RequestBody @Valid AddressRequest addressRequest,
                                               @PathVariable int id
    ) {
        return ApiResponse.<AddressResponse>builder()
                .result(addressService.updateAddress(id,addressRequest))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteAddress (@PathVariable int id) {
        return ApiResponse.<String>builder()
                .result(addressService.deleteAddress(id))
                .build();
    }
}
