create type user_role_enum as enum (
    'ADMIN',
    'USER'
);

create type user_status_enum as enum (
    'VERIFIED',
    'PENDING_VERIFICATION',
    'BANNED'
);

create type auth_provider_enum as enum (
    'LOCAL',
    'GOOGLE',
    'GITHUB'
);


create table if not exists user_account (
    id uuid primary key,
    username varchar(50) not null unique,
    username_changed_at timestamp,
    avatar_url varchar(255),
    email varchar(255) not null unique,
    password varchar(255),
    user_status user_status_enum not null,
    user_role user_role_enum not null,
    auth_provider auth_provider_enum not null,
    last_login_at timestamp,
    created_at timestamp not null,
    updated_at timestamp
);
