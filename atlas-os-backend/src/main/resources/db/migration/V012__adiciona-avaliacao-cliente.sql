alter table cliente add column nr_avaliacao_geral integer;
alter table cliente add column nm_observacao_avaliacao varchar(500);
alter table cliente add constraint ck_cliente_avaliacao_geral
    check (nr_avaliacao_geral is null or (nr_avaliacao_geral >= 1 and nr_avaliacao_geral <= 5));
