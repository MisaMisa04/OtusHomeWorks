package ru.koshkin.processor.homework;

import lombok.extern.slf4j.Slf4j;
import ru.koshkin.model.Message;
import ru.koshkin.processor.Processor;

import java.util.Date;

@Slf4j
public class ProcessorThrowsExceptionInEvenSecond implements Processor {
    @Override
    public Message process(Message message) {
        if ((new Date().getTime() / 1000) % 2 == 1) {
            throw new RuntimeException("It's even second");
        }
        return message;
    }
}
