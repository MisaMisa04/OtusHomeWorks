package ru.koshkin.jdbc.mapper;

import lombok.RequiredArgsConstructor;
import ru.koshkin.core.repository.DataTemplate;
import ru.koshkin.core.repository.executor.DbExecutor;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Сохраняет объект в базу, читает объект из базы
 */
@SuppressWarnings("java:S1068")
@RequiredArgsConstructor
public class DataTemplateJdbc<T> implements DataTemplate<T> {

    private final DbExecutor dbExecutor;
    private final EntitySQLMetaData entitySQLMetaData;
    private final EntityClassMetaData<T> entityClassMetaData;

    @Override
    public Optional<T> findById(Connection connection, long id) {
        final String selectByIdSql = entitySQLMetaData.getSelectByIdSql();
        return this.dbExecutor.executeSelect(connection, selectByIdSql, List.of(id), rs -> {
            try {
                if (!rs.next())
                    return null;
                // we already performed rs.next so now we're on row - one and only!
                T object = entityClassMetaData.getConstructor().newInstance();
                // next goes like object.set(..., rs.getObject(...))
                entityClassMetaData.getAllFields().forEach(field -> {
                    final String fieldName = field.getName();
                    final Object val;
                    try {
                        field.setAccessible(true);
                        val = rs.getObject(fieldName);
                        field.set(object, val);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
                return object;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public List<T> findAll(Connection connection) {
        // same as findById, but iterate
        final String selectAllSql = entitySQLMetaData.getSelectAllSql();
        return this.dbExecutor.executeSelect(connection, selectAllSql, List.of(), rs -> {
            try {
                final List<T> objects = new ArrayList<>();
                while (rs.next()) {
                    T object = entityClassMetaData.getConstructor().newInstance();
                    entityClassMetaData.getAllFields().forEach(field -> {
                        field.setAccessible(true);
                        final String fieldName = field.getName();
                        final Object val;
                        try {
                            val = rs.getObject(fieldName);
                            field.set(object, val);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    });
                    objects.add(object);
                }
                return objects;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).orElse(new ArrayList<>());

    }

    @Override
    public long insert(Connection connection, T entity) {
        final List<Object> values = entityClassMetaData.getFieldsWithoutId().stream()
                .map(field -> {
                    field.setAccessible(true);
                    try {
                        return field.get(entity);
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                })
                .toList();
        final String insertSql = entitySQLMetaData.getInsertSql();
        return this.dbExecutor.executeStatement(connection, insertSql, values);
    }

    @Override
    public void update(Connection connection, T entity) {
        final String updateSql = entitySQLMetaData.getUpdateSql();
        final List<Object> values = new ArrayList<>(entityClassMetaData.getAllFields().stream()
                .map(field -> {
                    field.setAccessible(true);
                    try {
                        return field.get(entity);
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                })
                .toList());
        try {
            Field idField = entityClassMetaData.getIdField();
            idField.setAccessible(true);
            final Object id = idField.get(entity); // last one - WHERE id=?
            values.add(id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        dbExecutor.executeStatement(connection, updateSql, values);
    }
}
