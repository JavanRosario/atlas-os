alter table usuario
    add column nm_email varchar(255) not null;

alter table usuario
    add constraint uk_usuario_email unique (nm_email);

create index idx_usuario_empresa_id on usuario (empresa_id);
