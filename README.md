# PsiClin_Frontend

Aplicação multiplataforma para gerenciamento de uma clínica de psicologia, desenvolvida como projeto acadêmico pelos alunos do curso de Desenvolvimento de Software Multiplataforma (DSM) da Fatec Itaquera.

## Identificação do projeto

- **Nome do projeto:** PsiClin
- **Grupo:** Agostinho Benigno Monteiro Gutierrez, Afonso Rocha Sprocatti, Eduarda Josileide da Silva, Lindalva Carlos da Silva, Westes Mesquita da Silva Oliveira.
- **Repositório do backend:** https://github.com/sistema-psicologo-dsm-6/PsiClin-Backend
- **Repositório do frontend:** [https://github.com/sistema-psicologo-dsm-6/PsiClinFrontend](https://github.com/sistema-psicologo-dsm-6/PsiClin_Frontend.git)
  
## Integrantes e entidades


| Usuário GitHub | Integrante | Entidades/CRUDs |
| --- | --- | --- |
| `agostinho58` | Agostinho Benigno Monteiro Gutierrez | Agenda e Bloqueio de Agenda |
| `Dalvinha75` | Lindalva Carlos da Silva | Prontuário e Sala de Atendimento |
| `Eduardajs3` | Eduarda Josileide da Silva | Paciente, Horário Disponível e Pagamento; Dashboard |
| `Hush9K` | Afonso Rocha Sprocatti | Funcionário, Convênio e Evolução Clínica |
| `westes.mso` | Westes Mesquita da Silva Oliveira | Psicólogo, Recepcionista e Tipo de Atendimento; contribuições gerais em autenticação, configuração e documentação |

## Descrição da aplicação

O PsiClin é uma aplicação multiplataforma desenvolvida para auxiliar no gerenciamento da rotina de uma clínica de psicologia.

A solução reúne funcionalidades administrativas e clínicas em um único sistema, permitindo organizar informações de pacientes, profissionais, funcionários, agendas, horários disponíveis, salas de atendimento, convênios, pagamentos, prontuários e evoluções clínicas.

O sistema busca solucionar problemas comuns na administração de clínicas, como a descentralização de informações, dificuldade no controle de agendamentos, conflitos de horários, organização de prontuários e acompanhamento financeiro.

## Tecnologias utilizadas

- Kotlin Multiplatform e Kotlin
- Compose Multiplatform e Material 3
- Ktor Client para comunicação HTTP/REST
- Kotlin Serialization e kotlinx-datetime
- Navigation 3
- Gradle
- Android, Desktop (JVM), JavaScript e WebAssembly como alvos configurados

## Arquitetura e organização

 A arquitetura existente é a do frontend multiplataforma:

| Camada/responsabilidade | Pasta |
| --- | --- |
| Modelos de domínio e enums | `shared/src/commonMain/kotlin/edu/front/psi/clin/model/` |
| Acesso a dados e integração com API REST (inclui autenticação e sessão) | `shared/src/commonMain/kotlin/edu/front/psi/clin/api/` |
| Estado e lógica de apresentação dos módulos | `shared/src/commonMain/kotlin/edu/front/psi/clin/viewModel/` |
| Telas de formulário, listagem e autenticação | `shared/src/commonMain/kotlin/edu/front/psi/clin/ui/screens/` |
| Componentes reutilizáveis da interface | `shared/src/commonMain/kotlin/edu/front/psi/clin/ui/componentes/` |
| Rotas e navegação | `shared/src/commonMain/kotlin/edu/front/psi/clin/navigation/` |
| Regras de autorização por perfil | `shared/src/commonMain/kotlin/edu/front/psi/clin/security/` |
| Tema e estilos | `shared/src/commonMain/kotlin/edu/front/psi/clin/ui/theme/` |


O módulo shared permite reutilizar modelos, componentes e regras de apresentação nas diferentes plataformas. O projeto não possui uma camada de backend implementada neste repositório.

Os módulos de entrada por plataforma são:

| Plataforma | Pasta |
| --- | --- |
| Android | `androidApp/src/main/` |
| Desktop | `desktopApp/src/main/` |
| Web (JavaScript/WebAssembly) | `webApp/src/webMain/` |

## Requisitos

- Git para clonar o repositório remoto.
- JDK em uma versão compatível com a configuração do projeto.
- Android Studio com Android SDK para executar no Android.
- Navegador compatível para executar as versões Web.

O Gradle Wrapper baixa a versão necessária do Gradle na primeira execução. A compilação também pode baixar dependências, portanto é necessário acesso à internet na configuração inicial.

## Instalação

Clone o repositório remoto do grupo:

```powershell
git clone https://github.com/sistema-psicologo-dsm-6/PsiClin_Frontend.git
cd PsiClin_Frontend
```

Abra a pasta do projeto no VS Code, Android Studio ou use o terminal com o Gradle Wrapper incluído.

## Configuração da API e Variáveis de Ambiente

O frontend utiliza uma variável de ambiente para definir o endereço do backend responsável pelo processamento das requisições HTTP/REST.

O projeto disponibiliza o arquivo `.env.example`, que contém os endereços dos servidores disponíveis para utilização.

### 1. Criando o arquivo `.env`

Após clonar o repositório, crie uma cópia do arquivo `.env.example` com o nome `.env`.

**No PowerShell, execute o seguinte comando:**

```powershell
Copy-Item .env.example .env
```

Em seguida, abra o arquivo `.env` na raiz do projeto para configurar o endereço do servidor que será utilizado.

### 2. Configurando o servidor

No arquivo `.env`, escolha uma das opções abaixo e mantenha apenas uma variável `API_BASE_URL` ativa por vez.

#### Render (servidor gratuito)

```env
API_BASE_URL=https://psiclin-backend.onrender.com
```

**Observação:** Por se tratar de um servidor gratuito, as primeiras requisições podem levar até aproximadamente 5 minutos para responder devido ao processo de inicialização do servidor.

#### Back4App (servidor em nuvem)

```env
API_BASE_URL=https://psiclinbackend-nbcjswz0.back4.app
```

Servidor disponibilizado em nuvem, sujeito à disponibilidade da hospedagem.

#### Localhost (desenvolvimento local)

```env
API_BASE_URL=http://localhost:8080
```

Utilizado quando o backend estiver sendo executado localmente na máquina, na porta `8080`.

### 3. Observações importantes

- O arquivo `.env.example` contém os endereços de referência para configuração.
- O arquivo `.env` define qual servidor será acessado pelo frontend.
- Mantenha apenas uma configuração `API_BASE_URL` ativa por vez.
- Não inclua senhas, tokens ou outras informações sensíveis no arquivo.
- O arquivo `.env` deve permanecer na raiz do projeto.
- Após modificar a URL da API, execute novamente a compilação do projeto para atualizar a configuração utilizada pelo aplicativo.

### 4. Exemplo de configuração

Exemplo de um arquivo `.env` utilizando o servidor Render:

```env
API_BASE_URL=https://psiclin-backend.onrender.com
```

**Importante:** Não é necessário manter todas as URLs no arquivo `.env`. Selecione apenas o ambiente desejado para evitar conflitos na configuração da API.
## Execução

Execute os comandos a partir da raiz do projeto. No Windows, use `.\gradlew.bat`; no macOS/Linux, use `./gradlew`.

### Desktop

```powershell
.\gradlew.bat :desktopApp:run
```

O aplicativo é aberto em uma janela Desktop.

### WebAssembly

```powershell
.\gradlew.bat :webApp:wasmJsBrowserDevelopmentRun
```

O Gradle inicia o servidor de desenvolvimento e abre a aplicação no navegador. O endereço local é informado no terminal.

### JavaScript

```powershell
.\gradlew.bat :webApp:jsBrowserDevelopmentRun
```

### Android

Conecte um dispositivo Android ou inicie um emulador configurado no Android Studio. Para gerar o APK de depuração:

```powershell
.\gradlew.bat :androidApp:assembleDebug
```

O APK é gerado em `androidApp/build/outputs/apk/debug/`. Também é possível abrir o projeto no Android Studio, selecionar a configuração Android e executar no dispositivo ou emulador.
## Acesso à aplicação

- **Desktop:** a aplicação é acessada na janela aberta pelo comando `:desktopApp:run`.
- **Web:** acesse no navegador o endereço local exibido pelo Gradle ao iniciar o servidor de desenvolvimento.
- **Android:** instale e abra o APK gerado ou execute a aplicação diretamente pelo Android Studio em um dispositivo/emulador.