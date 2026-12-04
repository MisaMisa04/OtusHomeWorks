package ru.koshkin.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.koshkin.Entities.ManyCol;
import ru.koshkin.core.repository.DataTemplate;
import ru.koshkin.core.sessionmanager.TransactionRunner;

import java.util.List;
import java.util.Optional;

public class DbServiceManyColImpl implements DBServiceManyCol {
    private static final Logger log = LoggerFactory.getLogger(DbServiceManyColImpl.class);

    private final DataTemplate<ManyCol> manyColDataTemplate;
    private final TransactionRunner transactionRunner;

    public DbServiceManyColImpl(TransactionRunner transactionRunner, DataTemplate<ManyCol> manyColDataTemplate) {
        this.transactionRunner = transactionRunner;
        this.manyColDataTemplate = manyColDataTemplate;
    }

    @Override
    public ManyCol saveManyCol(ManyCol manyCol) {
        return transactionRunner.doInTransaction(connection -> {
            if (manyCol.getId() == null) {
                var id = manyColDataTemplate.insert(connection, manyCol);
                var createdManyCol = manyCol.clone();
                createdManyCol.setId(id);
                log.info("created manyCol: {}", createdManyCol);
                return createdManyCol;
            }
            manyColDataTemplate.update(connection, manyCol);
            log.info("updated manyCol: {}", manyCol);
            return manyCol;
        });
    }

    @Override
    public  Optional<ManyCol> getManyCol(long id) {
        return transactionRunner.doInTransaction(connection -> {
            var manyColOptional = manyColDataTemplate.findById(connection, id);
            log.info("manyColOptional: {}", manyColOptional);
            return manyColOptional;
        });
    }

    @Override
    public List<ManyCol> findAll() {
        return transactionRunner.doInTransaction(connection -> {
            var manyColList = manyColDataTemplate.findAll(connection);
            log.info("ManyColList:{}", manyColList);
            return manyColList;
        });
    }
}
