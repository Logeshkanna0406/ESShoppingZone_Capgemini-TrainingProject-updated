package com.eshoppingzone.wallet.repository;

import com.eshoppingzone.wallet.entity.OwnerType;
import com.eshoppingzone.wallet.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {
    Optional<Wallet> findByOwnerIdAndOwnerType(Long ownerId, OwnerType ownerType);
    List<Wallet> findByOwnerId(Long ownerId);
}
