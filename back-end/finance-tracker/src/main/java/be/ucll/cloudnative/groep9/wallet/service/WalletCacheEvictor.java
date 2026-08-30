package be.ucll.cloudnative.groep9.wallet.service;

import be.ucll.cloudnative.groep9.config.CacheConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
public class WalletCacheEvictor {
    private static final Logger log = LoggerFactory.getLogger(WalletCacheEvictor.class);
    private final CacheManager cacheManager;

    public WalletCacheEvictor(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }
    public void evict(String walletId){
        if (walletId == null) return;
        final var cache = cacheManager.getCache(CacheConfig.WALLET_DTO);
        if (cache == null) return;
        try {
            cache.evict(walletId);
            log.info("Evicted wallet from cache: {}", walletId);
        }catch (RuntimeException exception){
            log.warn("Cache EVICT mislukt voor wallet {}: {}", walletId, exception.getMessage());
        }
    }

    public void evictAll(Collection<String> walletIds){
        if (walletIds == null) return;
        walletIds.forEach(this::evict);
    }
}
