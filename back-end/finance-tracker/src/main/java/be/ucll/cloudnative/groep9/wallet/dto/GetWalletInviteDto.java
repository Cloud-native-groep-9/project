package be.ucll.cloudnative.groep9.wallet.dto;

public record GetWalletInviteDto(
        String walletName,
        String fromUserEmail,
        String toUserEmail,
        String walletInviteId) {

}
