package be.ucll.cloudnative.groep9.wallet.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.user.service.UserService;
import be.ucll.cloudnative.groep9.validation.BusinessException;
import be.ucll.cloudnative.groep9.validation.NotFoundException;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletInviteDto;
import be.ucll.cloudnative.groep9.wallet.dto.GetWalletInviteDto;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.model.WalletInvite;
import be.ucll.cloudnative.groep9.wallet.model.WalletInviteStatus;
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

    public WalletInvite getById(String id) {
        return walletInviteRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("WalletInvite not found: " + id));
    }

    public WalletInvite createWalletInvite(CreateWalletInviteDto dto, String fromUserEmail) {
        final var fromUser = userService.getUserByEmail(fromUserEmail);
        final var toUser = userService.getUserByEmail(dto.toUserEmail());
        final var wallet = walletService.getWalletById(dto.walletId());

        if (wallet.getUserIds().contains(toUser.getId()))
            throw new BusinessException("This user has already been added to this wallet.");

        final var alreadyInvited = walletInviteRepository
                .findAllByToUserIdAndStatus(toUser.getId(), WalletInviteStatus.PENDING)
                .stream()
                .anyMatch(invite -> invite.getWalletId().toString().equals(dto.walletId()));

        if (alreadyInvited)
            throw new BusinessException("This user already has a pending invite for this wallet.");

        return walletInviteRepository.save(new WalletInvite(
                new WalletId(UUID.fromString(dto.walletId())),
                new UserId(UUID.fromString(fromUser.getId())),
                new UserId(UUID.fromString(toUser.getId()))));
    }

    private GetWalletInviteDto toDto(WalletInvite invite) {
        final var fromEmail = userService.getUserById(invite.getFromUserId().toString()).getEmail();
        final var toEmail = userService.getUserById(invite.getToUserId().toString()).getEmail();
        final var wallet = walletService.getWalletById(invite.getWalletId().toString());
        return new GetWalletInviteDto(
                wallet.getName(),
                fromEmail,
                toEmail,
                invite.getId().toString());
    }

    public List<GetWalletInviteDto> getWalletInvites(String userEmail) {
        final var user = userService.getUserByEmail(userEmail);
        final var invites = walletInviteRepository.findAllByToUserId(user.getId());
        return invites.stream().map(invite -> toDto(invite)).toList();
    }

    public List<GetWalletInviteDto> getPendingWalletInvites(String userEmail) {
        final var user = userService.getUserByEmail(userEmail);
        final var invites = walletInviteRepository.findAllByToUserIdAndStatus(user.getId(),
                WalletInviteStatus.PENDING);
        return invites.stream().map(invite -> toDto(invite)).toList();
    }

    public void acceptWalletInvite(String inviteId, String toUserEmail) {
        final var walletInvite = getById(inviteId);
        final var wallet = walletService.getWalletById(walletInvite.getWalletId().toString());
        final var toUser = userService.getUserByEmail(toUserEmail);

        if (!walletInvite.getToUserId().toString().equals(toUser.getId()))
            throw new BusinessException("User doesn't match invite user");

        if (wallet.getUserIds().contains(toUser.getId()))
            throw new BusinessException("You are already added to this wallet.");

        walletInvite.setStatus(WalletInviteStatus.ACCEPTED);
        walletInviteRepository.save(walletInvite);
        walletService.addUserToWallet(walletInvite.getWalletId().toString(), toUser.getEmail());
        toUser.addWalletId(walletInvite.getWalletId().toString());
        userService.save(toUser);
    }

    public void declineWalletInvite(String inviteId, String toUserEmail) {
        final var walletInvite = getById(inviteId);
        final var toUser = userService.getUserByEmail(toUserEmail);

        if (!walletInvite.getToUserId().toString().equals(toUser.getId()))
            throw new BusinessException("User doesn't match invite user");

        walletInvite.setStatus(WalletInviteStatus.DECLINED);
        walletInviteRepository.save(walletInvite);
    }
}
