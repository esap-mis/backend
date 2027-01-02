create table role_user
(
    id bigserial not null,
    role_id bigint not null,
    user_id bigint not null,
    FOREIGN KEY (role_id) REFERENCES role (id),
    FOREIGN KEY (user_id) REFERENCES users (id),
    primary key (id)
);
