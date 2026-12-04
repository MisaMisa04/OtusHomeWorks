package ru.koshkin;

import lombok.extern.slf4j.Slf4j;
import ru.koshkin.handler.ComplexProcessor;
import ru.koshkin.listener.ListenerPrinterConsole;
import ru.koshkin.model.Message;
import ru.koshkin.model.ObjectForMessage;
import ru.koshkin.processor.homework.ProcessorSwapField11And12;
import ru.koshkin.processor.homework.ProcessorThrowsExceptionInEvenSecond;

import java.util.List;

@Slf4j
public class HomeWork {

    /*
    Реализовать to do:
      1. Добавить поля field11 - field13 (для field13 используйте класс ObjectForMessage)
      2. Сделать процессор, который поменяет местами значения field11 и field12
      3. Сделать процессор, который будет выбрасывать исключение в четную секунду (сделайте тест с гарантированным результатом)
            Секунда должна определяться во время выполнения.
            Тест - важная часть задания
            Обязательно посмотрите пример к паттерну Мементо!
      4. Сделать Listener для ведения истории (подумайте, как сделать, чтобы сообщения не портились)
         Уже есть заготовка - класс HistoryListener, надо сделать его реализацию
         Для него уже есть тест, убедитесь, что тест проходит
    */

    public static void main(String[] args) {

        var processors = List.of(new ProcessorSwapField11And12(), new ProcessorThrowsExceptionInEvenSecond());

        var complexProcessor = new ComplexProcessor(processors, ex -> {
            ex.printStackTrace();
        });
        var listenerPrinter = new ListenerPrinterConsole();
        complexProcessor.addListener(listenerPrinter);

        var message = new Message.Builder(1L)
                .field1("field1")
                .field2("field2")
                .field3("field3")
                .field6("field6")
                .field10("field10")
                .field12("field12")
                .field13(new ObjectForMessage())
                .build();

        var result = complexProcessor.handle(message);
        log.info("result:{}", result);

        complexProcessor.removeListener(listenerPrinter);

        /*
          по аналогии с Demo.class
          из элементов "to do" создать new ComplexProcessor и обработать сообщение
        */
    }
}
