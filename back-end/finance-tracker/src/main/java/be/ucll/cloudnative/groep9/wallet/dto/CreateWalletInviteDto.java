package be.ucll.cloudnative.groep9.wallet.dto;

import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;

public record CreateWalletInviteDto(
    WalletId walletId,
    UserId fromUserId,
    UserId toUserId
) {
    
}
