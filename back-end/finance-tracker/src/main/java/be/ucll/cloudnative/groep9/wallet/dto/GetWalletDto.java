package be.ucll.cloudnative.groep9.wallet.dto;

import java.math.BigDecimal;
import java.util.List;

public record GetWalletDto(
        String id,
        String name,
        BigDecimal budget,
        BigDecimal balance,
        List<String> userEmails,
        List<String> transactionIds,
        String ownerUserEmail) {

}
