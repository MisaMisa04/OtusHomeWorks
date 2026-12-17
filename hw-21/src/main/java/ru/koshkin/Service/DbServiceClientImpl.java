package ru.koshkin.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.koshkin.Core.repository.DataTemplate;
import ru.koshkin.Core.sessionmanager.TransactionManager;
import ru.koshkin.Entity.Client;
import ru.koshkin.cachehw.HwCache;
import ru.koshkin.cachehw.MyCache;

import java.util.List;
import java.util.Optional;

public class DbServiceClientImpl implements DBServiceClient {
    private static final Logger log = LoggerFactory.getLogger(DbServiceClientImpl.class);

    private final DataTemplate<Client> clientDataTemplate;
    private final TransactionManager transactionManager;

    private HwCache<Long, Client> cache;

    public DbServiceClientImpl(TransactionManager transactionManager, DataTemplate<Client> clientDataTemplate) {
        this.transactionManager = transactionManager;
        this.clientDataTemplate = clientDataTemplate;
        log.info("new DbServiceClientImpl, cache is disabled by default");
    }

    public void enableCache() {
        this.cache = new MyCache<>();
        this.cache.addListener((key, value, action) -> log.info("FROM CACHE: key:{}, value:{}, action: {}", key, value, action));
        log.info("Cache enabled!");
    }

    public void disableCache() {
        this.cache = null;
        log.info("Cache disabled!");
    }

    public boolean isCacheEnabled() {
        return this.cache != null;
    }

    private void storeClientInCache(long clientId, Client client) {
        try {
            final var cacheClient = client.clone();
            cacheClient.setId(null); // remove hard link to ID so GC could clean cache
            cache.put(clientId, cacheClient);
        } catch (NullPointerException e) {
            cache.put(clientId, null);
        }
    }

    private Client getClientFromCache(long clientId) {
        try {
            final var cacheClient = cache.get(clientId).clone();
            cacheClient.setId(clientId);
            return cacheClient;
        } catch (NullPointerException e) {
            return null;
        }
    }

    @Override
    public Client saveClient(Client client) {
        return transactionManager.doInTransaction(session -> {
            var clientCloned = client.clone();
            if (client.getId() == null) {
                var savedClient = clientDataTemplate.insert(session, clientCloned);
                log.info("created client: {}", clientCloned);
                if (isCacheEnabled())
                    storeClientInCache(savedClient.getId(), savedClient);
                return savedClient;
            }
            var savedClient = clientDataTemplate.update(session, clientCloned);
            if (isCacheEnabled())
                storeClientInCache(savedClient.getId(), savedClient);
            log.info("updated client: {}", savedClient);
            return savedClient;
        });
    }

    @Override
    public Optional<Client> getClient(long id) {
        if (isCacheEnabled()) {
            final var clientFromCache = getClientFromCache(id);
            if (clientFromCache != null)
                return Optional.of(clientFromCache);
        }
        return transactionManager.doInReadOnlyTransaction(session -> {
            var clientOptional = clientDataTemplate.findById(session, id);
            log.info("client: {}", clientOptional);
            if (isCacheEnabled() && clientOptional.isPresent())
                storeClientInCache(id, clientOptional.get());
            return clientOptional;
        });
    }

    // I think we won't use cache to findAll, but we'll put everything founded into cache
    @Override
    public List<Client> findAll() {
        return transactionManager.doInReadOnlyTransaction(session -> {
            var clientList = clientDataTemplate.findAll(session);
            log.info("clientList:{}", clientList);
            try {
                return clientList;
            } finally {
                if (isCacheEnabled())
                    clientList.forEach(client -> storeClientInCache(client.getId(), client));
            }
        });
    }
}
