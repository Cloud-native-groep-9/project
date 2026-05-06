package be.ucll.cloudnative.groep9.wallet.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.azure.spring.data.cosmos.repository.CosmosRepository;

import be.ucll.cloudnative.groep9.wallet.model.WalletInvite;
import be.ucll.cloudnative.groep9.wallet.model.WalletInviteStatus;

@Repository
public interface WalletInviteRepository extends CosmosRepository<WalletInvite, String> {

    List<WalletInvite> findAllByToUserId(String toUserId);

    List<WalletInvite> findAllByToUserIdAndStatus(String toUserId, WalletInviteStatus status);

    WalletInvite findFirstById(String WalletInviteId);
}
