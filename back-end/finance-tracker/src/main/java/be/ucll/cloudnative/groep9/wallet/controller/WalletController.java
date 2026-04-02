package be.ucll.cloudnative.groep9.wallet.controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import be.ucll.cloudnative.groep9.wallet.dto.ChangeBudgetDto;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletDto;
import be.ucll.cloudnative.groep9.wallet.dto.WalletResponse;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.service.WalletService;
import jakarta.validation.Valid;

@RestController()
@RequestMapping("/wallet")
public class WalletController {

    private WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/id")
    public Wallet getWalletById(@RequestParam UUID id) {
        return walletService.getWalletById(new WalletId(id));
    }

    @DeleteMapping("/delete")
    public WalletResponse deleteWalletById(@RequestParam UUID id) {
        return walletService.delete(new WalletId(id));
    }

    @PutMapping("/budget")
    public Wallet updateBudget(@RequestBody @Valid ChangeBudgetDto budget) {
        return walletService.changeBudget(new WalletId(budget.id()), budget.budget());
    }

    @PostMapping
    // When authentication is working, the user accessing this endpoint should
    // automatically be added as one of the users of the wallet
    public Wallet createWallet(@RequestBody @Valid CreateWalletDto dto) {
        Wallet wallet = new Wallet(dto.name());
        wallet.setBudget(dto.budget());
        return walletService.createWallet(wallet);
    }

}
