package be.ucll.cloudnative.groep9.wallet.service;

import be.ucll.cloudnative.groep9.user.service.UserService;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import be.ucll.cloudnative.groep9.user.dto.UserInput;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletInviteDto;
import be.ucll.cloudnative.groep9.wallet.dto.GetWalletInviteDto;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.model.WalletInvite;
import be.ucll.cloudnative.groep9.wallet.model.WalletInvite.Status;
import be.ucll.cloudnative.groep9.wallet.repository.WalletInviteRepository;

@Service
@Validated
public class WalletInviteService {

    private final WalletService walletService;
    private final UserService userService;
    private final WalletInviteRepository walletInviteRepository;

    public WalletInviteService(WalletInviteRepository walletInviteRepository, UserService userService,
            WalletService walletService) {
        this.walletInviteRepository = walletInviteRepository;
        this.userService = userService;
        this.walletService = walletService;
    }

    public WalletInvite createWalletInvite(CreateWalletInviteDto walletInviteDto, String fromUserEmail) {
        User fromUser = userService.getUserByEmail(fromUserEmail);
        User toUser = userService.getUserByEmail(walletInviteDto.toUserEmail());
        Wallet wallet = walletService.getWalletById(walletInviteDto.walletId());

        if (wallet.getUserIds().contains(toUser.getId())) {
            throw new RuntimeException("This user has already been added to this wallet.");
        }

        List<GetWalletInviteDto> pendingInvites = getPendingWalletInvites(walletInviteDto.toUserEmail());

        boolean inviteAlreadyExistsForWallet = pendingInvites.stream()
                .anyMatch(invite -> invite.walletId().equals(walletInviteDto.walletId()));

        if (inviteAlreadyExistsForWallet) {
            throw new RuntimeException("This user already has a pending invite for this wallet.");
        }

        WalletInvite walletInvite = new WalletInvite(
                new WalletId(UUID.fromString(walletInviteDto.walletId())),
                new UserId(UUID.fromString(fromUser.getId())),
                new UserId(UUID.fromString(toUser.getId())));

        return walletInviteRepository.save(walletInvite);
    }

    public List<GetWalletInviteDto> getWalletInvites(String userEmail) {
        User user = userService.getUserByEmail(userEmail);

        List<WalletInvite> walletInvites = walletInviteRepository.findAllByToUserId(user.getId());

        return walletInvites.stream()
                .map(invite -> new GetWalletInviteDto(
                        invite.getWalletId().toString(),
                        userService.getUserById(invite.getFromUserId().toString()).getEmail(),
                        userService.getUserById(invite.getToUserId().toString()).getEmail(),
                        invite.getId().toString())

                )
                .toList();
    }

    public List<GetWalletInviteDto> getPendingWalletInvites(String userEmail) {
        User user = userService.getUserByEmail(userEmail);

        List<WalletInvite> walletInvites = walletInviteRepository.findAllByToUserIdAndStatus(user.getId(),
                WalletInvite.Status.PENDING);

        return walletInvites.stream()
                .map(invite -> new GetWalletInviteDto(
                        invite.getWalletId().toString(),
                        userService.getUserById(invite.getFromUserId().toString()).getEmail(),
                        userService.getUserById(invite.getToUserId().toString()).getEmail(),
                        invite.getId().toString())

                )
                .toList();
    }

    public void acceptWalletInvite(String inviteId, String toUserEmail) {
        WalletInvite walletInvite = walletInviteRepository.findFirstById(inviteId);
        User toUser = userService.getUserByEmail(toUserEmail);
        Wallet wallet = walletService.getWalletById(walletInvite.getWalletId().toString());

        if (wallet.getUserIds().contains(toUser.getId())) {
            throw new RuntimeException("You are already added to this wallet.");
        }

        if (!walletInvite.getToUserId().toString().equals(toUser.getId().toString())) {
            throw new RuntimeException("User doesn't match invite user");
        }

        walletInvite.setStatus(Status.ACCEPTED);
        walletInviteRepository.save(walletInvite);

        walletService.addUserToWallet(walletInvite.getWalletId(), toUser.getEmail());

        toUser.addWalletId(walletInvite.getWalletId().toString());
        userService.updateUser(new UserInput(
                toUser.getName(),
                toUser.getEmail(),
                toUser.getPassword(),
                toUser.getWalletIds(),
                toUser.getId()));
        return;
    }

    public void declineWalletInvite(String inviteId, String toUserEmail) {
        WalletInvite walletInvite = walletInviteRepository.findFirstById(inviteId);
        User toUser = userService.getUserByEmail(toUserEmail);
        if (!walletInvite.getToUserId().toString().equals(toUser.getId().toString())) {
            throw new RuntimeException("User doesn't match invite user");
        }
        walletInvite.setStatus(Status.DECLINED);
        walletInviteRepository.save(walletInvite);
        return;
    }

}
