create sequence client_SEQ start with 1 increment by 1;
create sequence address_seq start with 1 increment by 1;
create sequence phone_seq start with 1 increment by 1;

create table addresses (
    id   bigint not null primary key,
    street varchar(50)
);

create table clients (
    id   bigint not null primary key,
    name varchar(250),
    address_id bigint REFERENCES addresses(id) ON UPDATE CASCADE ON DELETE SET NULL
);


create table phones (
    id   bigint not null primary key,
    number varchar(50),
    client_id bigint REFERENCES clients(id) ON UPDATE CASCADE ON DELETE SET NULL
)
