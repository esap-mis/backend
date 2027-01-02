create table users
(
    id bigserial not null,
    login varchar(255),
    password varchar(255),
    clinic_id bigint not null,
    gender integer not null check (gender<=2 AND gender>=1),
    primary key (id)
);
