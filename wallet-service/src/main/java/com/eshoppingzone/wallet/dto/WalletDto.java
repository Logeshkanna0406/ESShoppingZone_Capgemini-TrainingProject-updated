package com.eshoppingzone.wallet.dto;

import com.eshoppingzone.wallet.entity.OwnerType;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletDto {
    private Long walletId;
    private Long ownerId;
    private OwnerType ownerType;
    private BigDecimal balance;
    private List<StatementDto> statements;
}
