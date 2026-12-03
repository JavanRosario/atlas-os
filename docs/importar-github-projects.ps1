<#
.SYNOPSIS
    Importa o backlog Kanban do Atlas OS (Labels, Milestones e Issues) para o GitHub
    e adiciona automaticamente os cards no GitHub Projects v2.

.DESCRIPTION
    Lê docs/kanban-atlas-os.json e usa o GitHub CLI (gh) para criar:
      1. Todas as Labels padronizadas (epic:*, release:*, camada:*, prioridade:*)
      2. Os Milestones de release (MVP, V1, V2)
      3. Todas as Issues com User Story (INVEST), Critérios Gherkin e Checklist Técnico (idempotente: não duplica!)
      4. (Opcional) Adiciona todas as Issues ao seu GitHub Project v2 e configura a coluna inicial de Status.

.PARAMETER Repo
    Repositório no formato "owner/repo". Padrão: "JavanRosario/atlas-os".

.PARAMETER Owner
    Usuário ou organização dona do GitHub Project. Padrão: "JavanRosario".

.PARAMETER ProjectNumber
    Número do GitHub Project v2 (visível na URL: github.com/users/<Owner>/projects/<ProjectNumber>).
    Se omitido ou 0, cria apenas Labels, Milestones e Issues no repositório.

.PARAMETER AtualizarExistentes
    Quando informado, atualiza título, descrição, milestone e labels das issues que já existem no GitHub
    (por padrão preserva #1-#4; combine com -IncluirOriginais para atualizar inclusive #1-#4).

.PARAMETER IncluirOriginais
    Usado junto com -AtualizarExistentes para sobrescrever também as issues #1-#4 (AUTH-01..04) com o novo padrão.

.PARAMETER DryRun
    Simula toda a execução exibindo o que seria criado, sem chamar a API do GitHub.

.EXAMPLE
    # 1. Simular antes de criar qualquer coisa:
    powershell -ExecutionPolicy Bypass -File .\docs\importar-github-projects.ps1 -DryRun

.EXAMPLE
    # 2. Criar novos cards e atualizar todas as issues/milestones existentes no Project #3:
    powershell -ExecutionPolicy Bypass -File .\docs\importar-github-projects.ps1 -Repo "JavanRosario/atlas-os" -Owner "JavanRosario" -ProjectNumber 3 -AtualizarExistentes -IncluirOriginais
#>

[CmdletBinding()]
param(
    [string]$Repo = "JavanRosario/atlas-os",
    [string]$Owner = "JavanRosario",
    [int]$ProjectNumber = 0,
    [switch]$AtualizarExistentes,
    [switch]$IncluirOriginais,
    [switch]$DryRun
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$jsonPath = Join-Path $PSScriptRoot "kanban-atlas-os.json"
if (-not (Test-Path $jsonPath)) {
    throw "Arquivo não encontrado: $jsonPath"
}

$data = Get-Content -Path $jsonPath -Raw -Encoding UTF8 | ConvertFrom-Json

Write-Host "=== Importador Kanban Atlas OS -> GitHub Projects ===" -ForegroundColor Cyan
Write-Host "Repositório : $Repo"
Write-Host "Issues JSON : $($data.issues.Count) cards | $($data.labels.Count) labels | $($data.milestones.Count) milestones"
if ($ProjectNumber -gt 0) {
    Write-Host "Project v2  : #$ProjectNumber (owner: $Owner)"
}
if ($AtualizarExistentes) {
    Write-Host "Modo        : AtualizarExistentes ATIVO (atualiza issues já criadas com o texto novo)" -ForegroundColor Magenta
}
if ($DryRun) {
    Write-Host "MODO DRY-RUN ATIVO (nenhuma alteração será feita no GitHub)" -ForegroundColor Yellow
}

if (-not $DryRun) {
    if (-not (Get-Command gh -ErrorAction SilentlyContinue)) {
        throw "GitHub CLI (gh) não encontrado. Instale com: winget install GitHub.cli"
    }

    gh auth status 2>&1 | Out-Null
    if ($LASTEXITCODE -ne 0) {
        throw "Você não está autenticado no GitHub CLI. Execute: gh auth login"
    }
}

# ---------------------------------------------------------------------------
# 1. Labels
# ---------------------------------------------------------------------------
Write-Host "`n[1/4] Sincronizando Labels..." -ForegroundColor Green
foreach ($label in $data.labels) {
    if ($DryRun) {
        Write-Host "  [DRY-RUN] label: $($label.name) (#$($label.color))"
        continue
    }
    gh label create $label.name --repo $Repo --color $label.color --description $label.description --force | Out-Null
    Write-Host "  OK label: $($label.name)"
}

# ---------------------------------------------------------------------------
# 2. Milestones
# ---------------------------------------------------------------------------
Write-Host "`n[2/4] Sincronizando Milestones..." -ForegroundColor Green
$existingMilestones = @{}
if (-not $DryRun) {
    $msJson = gh api "repos/$Repo/milestones?state=all&per_page=100" | ConvertFrom-Json
    foreach ($ms in $msJson) {
        $existingMilestones[$ms.title] = $ms.number
    }
}

foreach ($ms in $data.milestones) {
    if ($DryRun) {
        Write-Host "  [DRY-RUN] milestone: $($ms.title)"
        continue
    }
    if ($existingMilestones.ContainsKey($ms.title)) {
        if ($AtualizarExistentes) {
            gh api "repos/$Repo/milestones/$($existingMilestones[$ms.title])" -X PATCH -f description="$($ms.description)" | Out-Null
            Write-Host "  Atualizado milestone: $($ms.title)" -ForegroundColor Cyan
        } else {
            Write-Host "  Já existe milestone: $($ms.title)" -ForegroundColor DarkGray
        }
    } else {
        gh api "repos/$Repo/milestones" -X POST -f title="$($ms.title)" -f description="$($ms.description)" | Out-Null
        Write-Host "  Criado milestone: $($ms.title)"
    }
}

# ---------------------------------------------------------------------------
# 3. Issues (idempotente por prefixo [CODE])
# ---------------------------------------------------------------------------
Write-Host "`n[3/4] Criando Issues..." -ForegroundColor Green
$existingByCode = @{}
if (-not $DryRun) {
    $existingIssues = gh issue list --repo $Repo --state all --limit 500 --json number,title,url | ConvertFrom-Json
    foreach ($ei in $existingIssues) {
        if ($ei.title -match '^\[([A-Z]+-\d+)\]') {
            $existingByCode[$Matches[1]] = [PSCustomObject]@{ Number = $ei.number; Url = $ei.url }
        }
    }
}

$issueUrls = @()

foreach ($issue in $data.issues) {
    $criteriosMd = ($issue.criteriosAceitacao | ForEach-Object { "- $_" }) -join "`n"
    $checklistMd = ($issue.checklistTecnico | ForEach-Object { "- [ ] $_" }) -join "`n"
    $rfsText = ($issue.rfs -join ", ")
    $rnsText = ($issue.rns -join ", ")

    $body = @"
## User Story (INVEST)
$($issue.story)

## Rastreabilidade
- **Requisitos Funcionais**: $rfsText
- **Regras de Negócio**: $rnsText
- **Status inicial sugerido**: ``$($issue.status)``

## Critérios de Aceitação (Gherkin)
$criteriosMd

## Checklist Técnico
$checklistMd
"@

    if ($DryRun) {
        Write-Host "  [DRY-RUN] $($issue.title) | Milestone: $($issue.milestone) | Status: $($issue.status)"
        continue
    }

    if ($existingByCode.ContainsKey($issue.code)) {
        $existing = $existingByCode[$issue.code]
        if ($AtualizarExistentes -and ($IncluirOriginais -or $existing.Number -ge 24)) {
            $editArgs = @(
                "issue", "edit", "$($existing.Number)",
                "--repo", $Repo,
                "--title", $issue.title,
                "--body", $body,
                "--milestone", $issue.milestone
            )
            foreach ($lbl in $issue.labels) {
                $editArgs += @("--add-label", $lbl)
            }
            & gh @editArgs | Out-Null
            Write-Host "  Atualizada [$($issue.code)] (#$($existing.Number)) -> $($existing.Url)" -ForegroundColor Cyan
        } else {
            Write-Host "  Já existe [$($issue.code)] -> $($existing.Url)" -ForegroundColor DarkGray
        }
        $issueUrls += [PSCustomObject]@{ Code = $issue.code; Url = $existing.Url; Status = $issue.status }
        continue
    }

    $argsList = @(
        "issue", "create",
        "--repo", $Repo,
        "--title", $issue.title,
        "--body", $body,
        "--milestone", $issue.milestone
    )
    foreach ($lbl in $issue.labels) {
        $argsList += @("--label", $lbl)
    }

    $createdUrl = (& gh @argsList).Trim()
    Write-Host "  Criada [$($issue.code)] -> $createdUrl"
    $issueUrls += [PSCustomObject]@{ Code = $issue.code; Url = $createdUrl; Status = $issue.status }
}

# ---------------------------------------------------------------------------
# 4. Adicionar ao GitHub Projects v2 (quando -ProjectNumber > 0)
# ---------------------------------------------------------------------------
if ($ProjectNumber -le 0) {
    Write-Host "`n[4/4] ProjectNumber não informado — pulando vinculação ao GitHub Projects." -ForegroundColor Yellow
    Write-Host "Dica: rode novamente passando -Owner `"$Owner`" -ProjectNumber <N> para jogar os cards no quadro!" -ForegroundColor Cyan
    exit 0
}

Write-Host "`n[4/4] Adicionando cards ao GitHub Project #$ProjectNumber..." -ForegroundColor Green
if ($DryRun) {
    Write-Host "  [DRY-RUN] Adicionaria $($data.issues.Count) cards ao Project #$ProjectNumber de $Owner."
    exit 0
}

$projectInfo = gh project view $ProjectNumber --owner $Owner --format json | ConvertFrom-Json
$fieldsInfo = gh project field-list $ProjectNumber --owner $Owner --format json | ConvertFrom-Json
$statusField = $fieldsInfo.fields | Where-Object { $_.name -eq "Status" } | Select-Object -First 1

$statusOptionMap = @{}
if ($statusField -and $statusField.options) {
    foreach ($opt in $statusField.options) {
        $statusOptionMap[$opt.name.ToLower()] = $opt.id
    }
}

function Resolve-StatusOptionId([string]$desiredStatus) {
    $aliases = @{
        "backlog"     = @("backlog", "todo", "to do", "a fazer")
        "ready"       = @("pronto", "ready", "todo", "to do", "a fazer")
        "in progress" = @("em andamento", "in progress", "fazendo")
        "in review"   = @("em revisão", "em revisao", "in review", "revisão")
        "done"        = @("concluído", "concluido", "done", "feito")
    }
    $key = $desiredStatus.ToLower()
    $candidates = if ($aliases.ContainsKey($key)) { $aliases[$key] } else { @($key) }
    foreach ($cand in $candidates) {
        if ($statusOptionMap.ContainsKey($cand)) {
            return $statusOptionMap[$cand]
        }
    }
    return $null
}

foreach ($item in $issueUrls) {
    $added = gh project item-add $ProjectNumber --owner $Owner --url $item.Url --format json | ConvertFrom-Json
    Write-Host "  Card adicionado no Project: [$($item.Code)]"

    if ($statusField -and $added.id) {
        $optId = Resolve-StatusOptionId $item.Status
        if ($optId) {
            gh project item-edit `
                --project-id $projectInfo.id `
                --id $added.id `
                --field-id $statusField.id `
                --single-select-option-id $optId | Out-Null
        }
    }
}

Write-Host "`nConcluído com sucesso! Abra seu GitHub Project #$ProjectNumber para ver o quadro Kanban completo." -ForegroundColor Cyan
