package be.ucll.cloudnative.groep9.wallet.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.azure.spring.data.cosmos.repository.CosmosRepository;

import be.ucll.cloudnative.groep9.wallet.model.WalletInvite;

@Repository
public interface WalletInviteRepository extends CosmosRepository<WalletInvite, String> {

    public List<WalletInvite> findAllByToUserId(String toUserId);

    public List<WalletInvite> findAllByToUserIdAndStatus(String toUserId, WalletInvite.Status status);

    public WalletInvite findFirstById(String WalletInviteId);
}
