create table CONFIG
(
    config_property VARCHAR(255),
    config_value    LONGVARCHAR
);

create unique index config_config_property_uindex
    on config (config_property);

create table USERS
(
    user_id       BIGINT identity
        constraint users_pk
            primary key,
    user_login    VARCHAR(255),
    user_password VARCHAR(255),
    user_email    VARCHAR(255),
    user_active   BOOLEAN
);

create unique index users_user_email_uindex
    on users (user_email);

create unique index users_user_login_uindex
    on users (user_login);



create table ACCESS
(
    access_id   BIGINT not null
        constraint ACCESS_PK
            primary key,
    access_name VARCHAR(255)
);

create table ROLES
(
    role_id   BIGINT identity
        constraint ROLES_PK
            primary key,
    role_name VARCHAR(255)
);

create table ROLE_ACCESS
(
    ra_role   BIGINT
        constraint ROLE_ACCESS_ROLES_ROLE_ID_FK
            references ROLES,
    ra_access BIGINT
        constraint ROLE_ACCESS_ACCESS_ACCESS_ID_FK
            references ACCESS,
    constraint ROLE_ACCESS_PK
        primary key (ra_role, ra_access)
);

create unique index ROLES_ROLE_NAME_UINDEX
    on ROLES (role_name);


create table USER_ROLE
(
    ur_user BIGINT
        constraint USER_ROLE_USERS_USER_ID_FK
            references USERS,
    ur_role BIGINT
        constraint USER_ROLE_ROLES_ROLE_ID_FK
            references ROLES,
    constraint USER_ROLE_PK
        primary key (ur_user, ur_role)
);


INSERT INTO CONFIG
VALUES ('databaseVersion', '0');

INSERT INTO CONFIG
VALUES ('sessionTimeout', '2678400000');

INSERT INTO ROLES
VALUES (0, 'admin');

INSERT INTO ACCESS
VALUES (0, 'admin');

INSERT INTO ROLE_ACCESS
VALUES (0, 0);
