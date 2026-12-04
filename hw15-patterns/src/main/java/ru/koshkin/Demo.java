package ru.koshkin;

import lombok.extern.slf4j.Slf4j;
import ru.koshkin.handler.ComplexProcessor;
import ru.koshkin.listener.ListenerPrinterConsole;
import ru.koshkin.model.Message;
import ru.koshkin.processor.LoggerProcessor;
import ru.koshkin.processor.ProcessorConcatFields;
import ru.koshkin.processor.ProcessorUpperField10;

import java.util.List;

@Slf4j
public class Demo {

    public static void main(String[] args) {
        var processors = List.of(new ProcessorConcatFields(), new LoggerProcessor(new ProcessorUpperField10()));

        var complexProcessor = new ComplexProcessor(processors, ex -> {});
        var listenerPrinter = new ListenerPrinterConsole();
        complexProcessor.addListener(listenerPrinter);

        var message = new Message.Builder(1L)
                .field1("field1")
                .field2("field2")
                .field3("field3")
                .field6("field6")
                .field10("field10")
                .build();

        var result = complexProcessor.handle(message);
        log.info("result:{}", result);

        complexProcessor.removeListener(listenerPrinter);
    }
}
