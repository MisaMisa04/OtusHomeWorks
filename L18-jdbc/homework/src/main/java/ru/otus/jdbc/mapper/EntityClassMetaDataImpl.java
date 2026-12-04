package ru.otus.jdbc.mapper;

import lombok.Getter;
import lombok.SneakyThrows;
import ru.otus.Annotations.Id;
import ru.otus.Exceptions.AbsenceIdAnnotationException;
import ru.otus.Exceptions.SeveralIdAnnotationException;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

@Getter
public class EntityClassMetaDataImpl<T> implements EntityClassMetaData<T> {

    // some lil cache just not to run reflection each time
    // and also from now we guarantee the order of fields, really important!!!
    private final Field idField;
    private final Constructor<T> constructor;
    private final List<Field> allFields;
    private final List<Field> fieldsWithoutId;
    private final String name;

    public EntityClassMetaDataImpl(Class<T> clazz) {
        final List<Field> idFields = Arrays.stream(clazz.getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(Id.class))
                .toList();
        if (idFields.isEmpty())
            throw new AbsenceIdAnnotationException("No @Id annotation presents in class " + clazz.getName());
        else if (idFields.size() > 1)
            // that's OK if we have several @Id for real, but in this task we need only one field annotated
            throw new SeveralIdAnnotationException("Several @Id annotations presents in class " + clazz.getName());
        else
            this.idField = idFields.getFirst();
        this.allFields = List.of(clazz.getDeclaredFields());
        this.name = clazz.getSimpleName().toLowerCase(); // we have "clients" table, though class named "Clients", so got to lowercase it
        try {
            this.constructor = clazz.getDeclaredConstructor();
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
        this.fieldsWithoutId = Arrays.stream(clazz.getDeclaredFields())
                .filter(field -> !field.isAnnotationPresent(Id.class))
                .toList();

    }

}
