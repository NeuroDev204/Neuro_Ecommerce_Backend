package com.neuro.repository;

import com.neuro.entity.Address;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository  extends JpaRepository<Address, Integer> {
    Optional<Address> findByUserUserIdAndIsDefaultTrue(String userId);

    List<Address> findByUserUserIdAndIsDeletedFalse (String userId, Pageable pageable);
    Optional<Address> findByUserUserIdAndAddressIdAndIsDeletedFalse (String userId,Integer addressId );


}
