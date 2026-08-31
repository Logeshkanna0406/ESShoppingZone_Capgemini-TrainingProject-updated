package com.eshoppingzone.wishlist.service.impl;

import com.eshoppingzone.wishlist.dto.AddToWishlistRequest;
import com.eshoppingzone.wishlist.dto.WishlistDto;
import com.eshoppingzone.wishlist.dto.WishlistItemDto;
import com.eshoppingzone.wishlist.entity.WishlistItem;
import com.eshoppingzone.wishlist.repository.WishlistRepository;
import com.eshoppingzone.wishlist.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;

    @Override
    @Transactional
    public WishlistItemDto addToWishlist(Long customerId, AddToWishlistRequest request) {
        WishlistItem item = wishlistRepository.findByCustomerIdAndProductId(customerId, request.getProductId())
                .orElseGet(() -> WishlistItem.builder()
                        .customerId(customerId)
                        .productId(request.getProductId())
                        .build());

        WishlistItem saved = wishlistRepository.save(item);
        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public WishlistDto getCustomerWishlist(Long customerId) {
        List<WishlistItem> items = wishlistRepository.findByCustomerIdOrderByAddedAtDesc(customerId);
        List<WishlistItemDto> dtoList = items.stream().map(this::mapToDto).collect(Collectors.toList());

        return WishlistDto.builder()
                .customerId(customerId)
                .totalItems(dtoList.size())
                .items(dtoList)
                .build();
    }

    @Override
    @Transactional
    public void removeFromWishlist(Long customerId, Long productId) {
        wishlistRepository.deleteByCustomerIdAndProductId(customerId, productId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isInWishlist(Long customerId, Long productId) {
        return wishlistRepository.existsByCustomerIdAndProductId(customerId, productId);
    }

    @Override
    @Transactional
    public void clearWishlist(Long customerId) {
        wishlistRepository.deleteByCustomerId(customerId);
    }

    private WishlistItemDto mapToDto(WishlistItem item) {
        return WishlistItemDto.builder()
                .id(item.getId())
                .customerId(item.getCustomerId())
                .productId(item.getProductId())
                .addedAt(item.getAddedAt())
                .build();
    }
}
