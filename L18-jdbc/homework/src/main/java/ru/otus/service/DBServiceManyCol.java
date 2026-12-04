package ru.otus.service;

import ru.otus.Entities.ManyCol;
import ru.otus.crm.model.Manager;

import java.util.List;
import java.util.Optional;

public interface DBServiceManyCol {

    ManyCol saveManyCol(ManyCol manyCol);

    Optional<ManyCol> getManyCol(long id);

    List<ManyCol> findAll();
}
