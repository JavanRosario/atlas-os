alter table empresa
    add column if not exists nm_logo_url varchar(500);

alter table empresa
    add constraint uk_empresa_cnpj unique (nm_cnpj);
