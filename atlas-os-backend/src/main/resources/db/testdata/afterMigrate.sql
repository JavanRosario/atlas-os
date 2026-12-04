-- =============================================================================
-- Seed exclusivo de DESENVOLVIMENTO (carregado apenas no profile development-env)
-- Nunca é executado em produção (validado por ProductionProfileConfigTest).
-- =============================================================================

-- 1. Catálogo inicial de celulares (idempotente por fabricante + modelo)
INSERT INTO tb_dados_celular (nm_modelo, nm_fabricante, dt_lancamento, qt_memoria_ram, qt_armazenamento,
                              qt_tamanho_bateria, qt_tamanho_tela, nm_tecnologia_tela, nm_tecnologia_camera,
                              nm_tipo_conector_de_carga, nm_tensao_de_carga, nm_processador, qt_cameras_traseiras,
                              qt_camera_frontal_mp, bo_carregamento_sem_fio, bo_tecnologia_5g)
SELECT v.nm_modelo, v.nm_fabricante, v.dt_lancamento::date, v.qt_memoria_ram, v.qt_armazenamento,
       v.qt_tamanho_bateria, v.qt_tamanho_tela, v.nm_tecnologia_tela, v.nm_tecnologia_camera,
       v.nm_tipo_conector_de_carga, v.nm_tensao_de_carga, v.nm_processador, v.qt_cameras_traseiras,
       v.qt_camera_frontal_mp, v.bo_carregamento_sem_fio, v.bo_tecnologia_5g
FROM (VALUES
       ('iPhone 15 Pro Max', 'Apple', '2023-09-22', 8, 256,
        4441, 7, 'Super Retina XDR OLED', 'Tripla 48MP+12MP+12MP Telephoto',
        'USB Type-C 3.0', '25W', 'Apple A17 Pro', 3, 12, true, true),
       ('Galaxy S24 Ultra', 'Samsung', '2024-01-31', 12, 512,
        5000, 7, 'Dynamic AMOLED 2X', 'Quadrupla 200MP+50MP+12MP+10MP',
        'USB Type-C 3.2', '45W', 'Snapdragon 8 Gen 3', 4, 12, true, true),
       ('Redmi Note 13 Pro Plus', 'Xiaomi', '2023-09-21', 12, 512,
        5000, 6, 'CrystalRes AMOLED', 'Tripla 200MP+8MP+2MP OIS',
        'USB Type-C 2.0', '120W HyperCharge', 'MediaTek Dimensity 7200 Ultra', 3, 16, false, true),
       ('Moto G84 5G', 'Motorola', '2023-09-14', 8, 256,
        5000, 6, 'pOLED Display', 'Dupla 50MP OIS + 8MP UltraWide',
        'USB Type-C 2.0', '30W TurboPower', 'Snapdragon 695 5G', 2, 16, false, true),
       ('Zenfone 10 Compact', 'Asus', '2023-06-29', 16, 512,
        4300, 6, 'Super AMOLED 144Hz', 'Dupla 50MP Gimbal + 13MP Wide',
        'USB Type-C 2.0', '30W HyperCharge', 'Snapdragon 8 Gen 2', 2, 32, true, true),
       ('Galaxy A55 5G', 'Samsung', '2024-03-15', 8, 128,
        5000, 6, 'Super AMOLED FHD+', 'Tripla 50MP OIS + 12MP + 5MP',
        'USB Type-C 2.0', '25W FastCharge', 'Exynos 1480', 3, 32, false, true),
       ('Poco X6 Pro 5G', 'Xiaomi', '2024-01-11', 12, 512,
        5000, 6, 'Flow AMOLED', 'Tripla 64MP OIS + 8MP + 2MP',
        'USB Type-C 2.0', '67W TurboCharge', 'MediaTek Dimensity 8300 Ultra', 3, 16, false, true),
       ('iPhone 13', 'Apple', '2021-09-24', 4, 128,
        3227, 6, 'Super Retina XDR', 'Dupla 12MP Wide + 12MP UltraWide',
        'Lightning USB 2.0', '20W', 'Apple A15 Bionic', 2, 12, true, true),
       ('Edge 50 Ultra Premium', 'Motorola', '2024-04-16', 16, 1000,
        4500, 7, 'Super HD pOLED', 'Tripla 50MP+64MP Periscope+50MP',
        'USB Type-C 3.1', '125W TurboPower', 'Snapdragon 8s Gen 3', 3, 50, true, true),
       ('Pixel 8 Pro', 'Google', '2023-10-12', 12, 128,
        5050, 6, 'Super Actua LTPO OLED', 'Tripla 50MP+48MP Quad+48MP Tele',
        'USB Type-C 3.2', '30W PowerDelivery', 'Google Tensor G3', 3, 10, true, true)
) AS v(nm_modelo, nm_fabricante, dt_lancamento, qt_memoria_ram, qt_armazenamento,
       qt_tamanho_bateria, qt_tamanho_tela, nm_tecnologia_tela, nm_tecnologia_camera,
       nm_tipo_conector_de_carga, nm_tensao_de_carga, nm_processador, qt_cameras_traseiras,
       qt_camera_frontal_mp, bo_carregamento_sem_fio, bo_tecnologia_5g)
WHERE NOT EXISTS (
    SELECT 1 FROM tb_dados_celular c
    WHERE c.nm_fabricante = v.nm_fabricante AND c.nm_modelo = v.nm_modelo
);

-- 2. Usuário SUPER_ADMIN local (somente desenvolvimento — senha: Admin@123)
INSERT INTO usuario (nm_nome, nm_email, nm_password, nm_role, empresa_id)
VALUES (
    'Administrador Atlas OS',
    'admin@atlasos.com',
    '$2a$10$.YTVfjvX9GhSYGMRQ2S9xeJD/spBFxZW6mZ7k1.KGblfGVU6rNyZa',
    'SUPER_ADMIN',
    NULL
)
ON CONFLICT (nm_email) DO NOTHING;

-- 3. Empresa fictícia de teste (Empresa Admin Teste) + GERENTE inicial local (senha: Gerente@123)
INSERT INTO empresa (nm_nome_fantasia, nm_cnpj, nm_telefone, bo_assinatura, dt_validade)
VALUES (
    'Empresa Admin Teste',
    '11222333000181',
    '(11) 99999-0001',
    true,
    NOW() + INTERVAL '365 days'
)
ON CONFLICT (nm_cnpj) DO UPDATE SET nm_nome_fantasia = EXCLUDED.nm_nome_fantasia;

INSERT INTO usuario (nm_nome, nm_email, nm_password, nm_role, empresa_id)
SELECT
    'Gerente Empresa Admin Teste',
    'gerente@atlasos.com',
    '$2a$10$15NKRelU5UgwFxF00RMEdO7uUIQEa.3/5kCo9o.Bh0wQXEYRcKe/G',
    'GERENTE',
    e.cd_empresa
FROM empresa e
WHERE e.nm_cnpj = '11222333000181'
ON CONFLICT (nm_email) DO NOTHING;
