package ru.koshkin.Entities;

import lombok.*;
import ru.koshkin.Annotations.Id;

import java.sql.Timestamp;

@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ToString
public class ManyCol {
    @Id
    private Long id;
    private String name;
    private Float withPoint;
    private Integer anotherInt;
    private String anotherStr;
    private Timestamp hateThisTypeWithGuts;

    public ManyCol clone() {
        return new ManyCol(id, name, withPoint, anotherInt, anotherStr, hateThisTypeWithGuts);
    }
}
