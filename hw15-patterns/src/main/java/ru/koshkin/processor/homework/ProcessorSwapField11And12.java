package ru.koshkin.processor.homework;

import ru.koshkin.model.Message;
import ru.koshkin.processor.Processor;

public class ProcessorSwapField11And12 implements Processor {
    @Override
    public Message process(Message message) {
        return message.toBuilder()
                .field11(message.getField12())
                .field12(message.getField11())
                .build();
    }
}
