package be.ucll.cloudnative.groep9.wallet.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletInviteDto;
import be.ucll.cloudnative.groep9.wallet.dto.GetWalletInviteDto;
import be.ucll.cloudnative.groep9.wallet.model.WalletInvite;
import be.ucll.cloudnative.groep9.wallet.service.WalletInviteService;

@RestController
@RequestMapping("/wallet/invites")
public class WalletInviteController {
    private final WalletInviteService walletInviteService;

    public WalletInviteController(WalletInviteService walletInviteService) {
        this.walletInviteService = walletInviteService;
    }

    @GetMapping
    public List<GetWalletInviteDto> getPendingWalletInvites(Authentication authentication) {
        return walletInviteService.getPendingWalletInvites(authentication.getName());
    }

    @PostMapping
    public WalletInvite createWalletInvite(@RequestBody CreateWalletInviteDto createWalletInviteDto,
            Authentication authentication) {
        return walletInviteService.createWalletInvite(createWalletInviteDto, authentication.getName());
    }

    @PostMapping("/{inviteId}/accept")
    public ResponseEntity<Map<String, String>> acceptWalletInvite(@PathVariable String inviteId,
            Authentication authentication) {
        walletInviteService.acceptWalletInvite(inviteId, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Successfully accepted wallet invite."));
    }

    @PostMapping("/{inviteId}/decline")
    public ResponseEntity<Map<String, String>> declineWalletInvite(@PathVariable String inviteId,
            Authentication authentication) {
        walletInviteService.declineWalletInvite(inviteId, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Successfully denied wallet invite."));
    }
}
