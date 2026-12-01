create table estado
(
    cd_estado bigint generated always as identity primary key,
    nm_nome   varchar(155)
);


create table cidade
(
      cd_cidade bigint generated always as identity primary key,
    estado_id bigint,
    nm_nome   varchar(155),
    constraint fk_cidade_estado foreign key (estado_id) references estado (cd_estado)
);


