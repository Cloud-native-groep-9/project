package be.ucll.cloudnative.groep9.wallet.service;

import be.ucll.cloudnative.groep9.user.service.UserService;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.azure.cosmos.implementation.NotFoundException;

import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletInviteDto;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.model.WalletInvite;
import be.ucll.cloudnative.groep9.wallet.repository.WalletInviteRepository;

@Service
@Validated
public class WalletInviteService {

    private final UserService userService;
    private final WalletInviteRepository walletInviteRepository;

    public WalletInviteService(WalletInviteRepository walletInviteRepository, UserService userService) {
        this.walletInviteRepository = walletInviteRepository;
        this.userService = userService;
    }

    public WalletInvite createWalletInvite(CreateWalletInviteDto walletInviteDto, String fromUserEmail) {
        User fromUser = userService.getUserByEmail(fromUserEmail);
        User toUser = userService.getUserByEmail(walletInviteDto.toUserEmail());

        WalletInvite walletInvite = new WalletInvite(
                new WalletId(UUID.fromString(walletInviteDto.walletId())),
                new UserId(UUID.fromString(fromUser.getId())),
                new UserId(UUID.fromString(toUser.getId())));

        return walletInviteRepository.save(walletInvite);
    }

    public List<WalletInvite> getWalletInvites(String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        if (user == null) {
            throw new NotFoundException("User does not exist.");
        }
        List<WalletInvite> walletInvites = walletInviteRepository.findAllByToUserId(user.getId());
        return walletInvites;
    }

}
