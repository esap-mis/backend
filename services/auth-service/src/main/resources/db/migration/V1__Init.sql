create table role (
    id bigserial not null,
    name varchar(255) not null,
    primary key (id)
);
insert into role (name)
values ('ROLE_ADMIN'),
       ('ROLE_CHIEF_DOCTOR'),
       ('ROLE_DOCTOR'),
       ('ROLE_REGISTRANT'),
       ('ROLE_LABORATORY'),
       ('ROLE_PATIENT');
