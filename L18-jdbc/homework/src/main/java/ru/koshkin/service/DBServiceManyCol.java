package ru.koshkin.service;

import ru.koshkin.Entities.ManyCol;

import java.util.List;
import java.util.Optional;

public interface DBServiceManyCol {

    ManyCol saveManyCol(ManyCol manyCol);

    Optional<ManyCol> getManyCol(long id);

    List<ManyCol> findAll();
}
