package be.ucll.cloudnative.groep9.wallet.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import be.ucll.cloudnative.groep9.wallet.service.WalletService;


@RestController()
@RequestMapping("/wallet")
public class WalletController {

    private WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

}
