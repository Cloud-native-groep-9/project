package be.ucll.cloudnative.groep9.wallet.service;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;
import jakarta.validation.Valid;

@Service
@Validated
public class WalletService {

    @Autowired
    private WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

}
