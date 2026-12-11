package ru.koshkin.handler;


import ru.koshkin.listener.Listener;
import ru.koshkin.model.Message;

public interface Handler {
    Message handle(Message msg);

    void addListener(Listener listener);

    void removeListener(Listener listener);
}
