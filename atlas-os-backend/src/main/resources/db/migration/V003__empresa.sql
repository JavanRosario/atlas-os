create table empresa
(
    cd_empresa       bigint generated always as identity primary key,
    nm_nome_fantasia varchar(155),
    nm_cnpj          varchar(14),
    nm_telefone      varchar(9),
    bo_assinatura    boolean,
    dt_validade      timestamp not null
);