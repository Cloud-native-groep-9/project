package be.ucll.cloudnative.groep9.wallet.dto;

public record CreateWalletInviteDto(
        String toUserEmail,
        String walletId) {

}
