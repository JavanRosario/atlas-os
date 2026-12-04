package com.atlasos.atlas_os_backend.api.v1;

public final class ApiBasePaths {

    private static final String VERSAO = "1";
    public static final String ROOT = "/api/v" + VERSAO;
    public static final String AUTH_ROOT = ROOT + "/auth";
    public static final String USUARIO_ROOT = ROOT + "/usuarios";
    public static final String EMPRESA_ROOT = ROOT + "/empresas";
    public static final String CLIENTE_ROOT = ROOT + "/clientes";
    public static final String APARELHO_ROOT = ROOT + "/aparelhos";
    public static final String ORDEM_SERVICO_ROOT = ROOT + "/ordens-servico";
    public static final String PUBLICO_ORDEM_SERVICO_ROOT = ROOT + "/publico/ordens-servico";
    public static final String CELULAR_ROOT = ROOT + "/celulares";

    private ApiBasePaths() {
    }
}
