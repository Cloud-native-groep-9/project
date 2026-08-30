package be.ucll.cloudnative.groep9.wallet.dto;

import java.math.BigDecimal;
import java.util.List;

import be.ucll.cloudnative.groep9.transactions.dto.TransactionDto;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;

public record GetWalletDto(
                String id,
                String name,
                BigDecimal budget,
                BigDecimal balance,
                List<String> userEmails,
                List<TransactionDto> transactions,
                String ownerUserEmail) {

}
