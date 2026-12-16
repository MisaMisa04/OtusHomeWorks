package ru.koshkin.Service;

import java.util.List;
import java.util.Optional;
import ru.koshkin.Entity.Client;

public interface DBServiceClient {

    Client saveClient(Client client);

    Optional<Client> getClient(long id);

    List<Client> findAll();
}
