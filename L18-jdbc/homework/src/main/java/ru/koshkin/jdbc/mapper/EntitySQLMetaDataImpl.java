package ru.koshkin.jdbc.mapper;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

public class EntitySQLMetaDataImpl implements EntitySQLMetaData {

    // lil cache just to do it for once, not use reflection each time
    private final String tableName;
    private final List<Field> listFields;
    private final String idFieldName;
    private final List<Field> nonIdListFields;


    public EntitySQLMetaDataImpl(EntityClassMetaData<?> entityClassMetaData) {
        this.tableName = entityClassMetaData.getName();
        this.listFields = entityClassMetaData.getAllFields(); // same ordered as in EntityClassMetaData, really important!
        this.idFieldName = entityClassMetaData.getIdField().getName();
        this.nonIdListFields = entityClassMetaData.getFieldsWithoutId();
    }

    @Override
    public String getSelectAllSql() {
        final String selectedFields = String.join(", ", this.listFields.stream()
                .map(Field::getName)
                .toList());
        return String.format("SELECT %s\n FROM %s", selectedFields, this.tableName);
    }

    @Override
    public String getSelectByIdSql() {
        final String selectedFields = String.join(", ", this.listFields.stream()
                .map(Field::getName)
                .toList());
        return String.format("SELECT %s \nFROM %s \nWHERE %s=?", selectedFields, this.tableName, this.idFieldName);
    }

    @Override
    public String getInsertSql() {
        // since id field is serial, we won't paste id in insert query
        // this is the place where nonIdListFields is needed, I guess
        final String nonIdFields = String.join(", ", this.nonIdListFields.stream()
                .map(Field::getName)
                .toList());
        final String placeholders = String.join(", ", Collections.nCopies(this.nonIdListFields.size(), "?"));
        return String.format("INSERT INTO %s (%s) \nVALUES (%s)", this.tableName, nonIdFields, placeholders);
    }

    @Override
    public String getUpdateSql() {
        final String updatedFields = String.join(", \n", this.listFields.stream()
                .map(field -> String.format("%s=?", field.getName()))
                .toList());
        // we're gonna update by id according to DataTemplateJdbc.update method, so use WHERE filter
        return String.format("UPDATE %s \n SET %s \nWHERE %s=?", this.tableName, updatedFields, idFieldName);
    }
}
