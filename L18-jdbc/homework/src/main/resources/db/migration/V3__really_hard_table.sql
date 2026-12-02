create table manycol
(
    id   bigserial not null primary key,
    name varchar(50),
    withPoint real,
    anotherInt int,
    anotherStr varchar(50),
    hateThisTypeWithGuts timestamp
);