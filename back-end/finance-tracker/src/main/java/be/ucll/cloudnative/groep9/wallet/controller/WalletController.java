package be.ucll.cloudnative.groep9.wallet.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import be.ucll.cloudnative.groep9.wallet.dto.ChangeBudgetDto;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletDto;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletInviteDto;
import be.ucll.cloudnative.groep9.wallet.dto.GetWalletDto;
import be.ucll.cloudnative.groep9.wallet.dto.GetWalletInviteDto;
import be.ucll.cloudnative.groep9.wallet.dto.KickUserDto;
import be.ucll.cloudnative.groep9.wallet.dto.WalletResponse;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletInvite;
import be.ucll.cloudnative.groep9.wallet.service.WalletInviteService;
import be.ucll.cloudnative.groep9.wallet.service.WalletService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    private final WalletService walletService;
    private final WalletInviteService walletInviteService;

    public WalletController(WalletService walletService, WalletInviteService walletInviteService) {
        this.walletService = walletService;
        this.walletInviteService = walletInviteService;
    }

    @GetMapping("/id")
    public GetWalletDto getWalletById(@RequestParam String id, Authentication authentication) {
        return walletService.getWalletDtoById(id, authentication);
    }

    @DeleteMapping("/delete")
    public WalletResponse deleteWalletById(@RequestParam String id, Authentication authentication) {
        return walletService.delete(id, authentication);
    }

    @PutMapping("/leave")
    public WalletResponse leaveWallet(@RequestParam String id, Authentication authentication) {
        return walletService.leave(id, authentication);
    }

    @PutMapping("/kick")
    public WalletResponse kickUserFromWallet(@RequestBody KickUserDto kickUserDto,
            Authentication authentication) {
        return walletService.kickUserFromWallet(kickUserDto.walletId(), kickUserDto.userEmail(), authentication);
    }

    @PutMapping("/budget")
    public Wallet updateBudget(@RequestBody @Valid ChangeBudgetDto budget, Authentication authentication) {
        return walletService.changeBudget(budget.id(), budget.budget(), authentication);
    }

    @PostMapping
    public Wallet createWallet(@RequestBody @Valid CreateWalletDto dto, Authentication authentication) {
        return walletService.createWallet(dto, authentication);
    }

    @GetMapping("/invites")
    public List<GetWalletInviteDto> getPendingWalletInvites(Authentication authentication) {
        return walletInviteService.getPendingWalletInvites(authentication.getName());
    }

    @PostMapping("/invites")
    public WalletInvite createWalletInvite(@RequestBody CreateWalletInviteDto createWalletInviteDto,
            Authentication authentication) {
        return walletInviteService.createWalletInvite(createWalletInviteDto, authentication.getName());
    }

    @PostMapping("/invites/{inviteId}/accept")
    public ResponseEntity<Map<String, String>> acceptWalletInvite(@PathVariable String inviteId,
            Authentication authentication) {
        walletInviteService.acceptWalletInvite(inviteId, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Successfully accepted wallet invite."));
    }

    @PostMapping("/invites/{inviteId}/decline")
    public ResponseEntity<Map<String, String>> declineWalletInvite(@PathVariable String inviteId,
            Authentication authentication) {
        walletInviteService.declineWalletInvite(inviteId, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Successfully denied wallet invite."));
    }
}
