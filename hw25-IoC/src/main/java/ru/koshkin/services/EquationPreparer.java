package ru.koshkin.services;

import java.util.List;
import ru.koshkin.model.Equation;

public interface EquationPreparer {
    List<Equation> prepareEquationsFor(int base);
}
