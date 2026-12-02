create table usuario
(
    cd_usuario     bigint generated always as identity primary key,
    nm_nome     varchar(155) not null,
    nm_password varchar(155) not null,
    nm_role     varchar(20)  not null,
    empresa_id  bigint,

    constraint fk_usuario_empresa foreign key (empresa_id) references empresa (cd_empresa)
);