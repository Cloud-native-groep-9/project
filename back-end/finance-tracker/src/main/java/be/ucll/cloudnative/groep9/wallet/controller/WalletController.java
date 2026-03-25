package be.ucll.cloudnative.groep9.wallet.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.service.WalletService;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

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

    @GetMapping("/name")
    public Wallet getWallerByName(@RequestParam String name) {
        return walletService.getWalletByName(name);
    }

}
