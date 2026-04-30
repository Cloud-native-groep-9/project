package be.ucll.cloudnative.groep9.wallet.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.azure.spring.data.cosmos.repository.CosmosRepository;

import be.ucll.cloudnative.groep9.wallet.model.WalletInvite;
import be.ucll.cloudnative.groep9.wallet.model.WalletInviteId;

@Repository
public interface WalletInviteRepository extends CosmosRepository<WalletInvite, WalletInviteId> {

    public List<WalletInvite> findAllByToUserId(String toUserId);
}
