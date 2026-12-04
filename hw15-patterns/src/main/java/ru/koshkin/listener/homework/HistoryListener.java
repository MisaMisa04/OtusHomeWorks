package ru.koshkin.listener.homework;

import ru.koshkin.listener.Listener;
import ru.koshkin.model.Message;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class HistoryListener implements Listener, HistoryReader {


    private final Map<Long, Message> history = new HashMap<>();

    @Override
    public void onUpdated(Message msg) {
        final Message historyMsg=msg.clone();
        history.put(historyMsg.getId(), historyMsg);
    }

    @Override
    public Optional<Message> findMessageById(long id) {
        return Optional.ofNullable(history.get(id));
    }
}
