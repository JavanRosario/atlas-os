package com.atlasos.atlas_os_backend.application.seguranca;

public interface SecurityChecks {

    boolean isAutenticado();

    Long getUsuarioId();

    Long getEmpresaId();

    boolean isSuperAdmin();

    boolean isGerente();

    boolean temAutoridade(String autoridade);

    boolean pertenceAEmpresa(Long empresaId);

    boolean podeAcessarRecursoDaEmpresa(Long empresaId);

    boolean podeGerenciarUsuarios();

    boolean podeGerenciarUsuariosDaEmpresa(Long empresaId);

    boolean assinaturaEmpresaAtiva();

    boolean isProprioUsuario(Long usuarioId);
}
