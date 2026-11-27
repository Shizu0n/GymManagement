# 🏋️‍♂️ Sistema de Gestão de Academia

Projeto full-stack em Java para gestão de academias, com backend Spring Boot e interface desktop Java Swing.

---

## Conteúdo

- [Visão Geral](#visão-geral)
- [Stack e Ferramentas](#stack-e-ferramentas)
- [Arquitetura](#arquitetura)
- [Fluxo Principal](#fluxo-principal)
- [Funcionalidades Centrais](#funcionalidades-centrais)
- [Métricas do Projeto](#métricas-do-projeto)
- [Pré-requisitos](#pré-requisitos)
- [Configuração Local](#configuração-local)
- [Scripts e Execução](#scripts-e-execução)
- [Variáveis de Ambiente](#variáveis-de-ambiente)
- [Qualidade e Validação](#qualidade-e-validação)
- [Diagramas](#diagramas)
- [Autores](#autores)

## Visão Geral

### Objetivos

- Cobrir operações administrativas de academia em um único sistema.
- Centralizar dados de alunos, planos, matrículas, frequência, pagamentos e treinos.
- Demonstrar integração entre uma API REST e um frontend desktop Java.

### Situação em que o sistema se aplica

- Academias de pequeno e médio porte com controle operacional diário.
- Cenários de estudo para arquitetura Java com camadas e persistência relacional.
- Projetos em que é útil separar backend de regras e frontend de operação.

### Solução implementada

A solução foi dividida em dois blocos:

- Backend Spring Boot (REST + regras + persistência JPA/MySQL).
- Frontend Java Swing consumindo API via cliente HTTP próprio.

### Por que essa solução

- Spring Boot acelera construção de APIs robustas com ecossistema consolidado.
- Swing permite uma interface desktop rica sem dependências web.
- Separar UI e API facilita manutenção e evolução de cada camada independentemente.

## Stack e Ferramentas

### Backend

- Java 21
- Spring Boot 3.5.6
- Spring Web
- Spring Data JPA
- Spring Validation

### Frontend desktop

- Java Swing
- Cliente HTTP interno (`ApiClient`) para integração REST

### Banco de dados e build

- MySQL (driver `mysql-connector-j:8.1.0`)
- H2 em runtime de teste
- Gradle
- dotenv para Spring (`me.paulschwarz:spring-dotenv`)

## Arquitetura

```text
GymManagement/
  demo/
    src/main/java/com/example/demo/
      controller/
      service/
      repository/
      entity/
      dto/
      exception/
      ui/
    src/test/java/
    build.gradle
```

### Camadas

- Controller: exposição de endpoints REST por domínio.
- Service: regras de negócio e orquestração.
- Repository: acesso a dados via Spring Data JPA.
- Entity/DTO: modelo persistente e contratos de entrada/saída.
- UI Swing: operação do sistema com abas e painéis por módulo.

## Fluxo Principal

```mermaid
flowchart LR
  O[Operador] --> UI[Java Swing UI]
  UI --> HTTP[ApiClient]
  HTTP --> API[Spring Boot Controllers]
  API --> SVC[Services]
  SVC --> REP[Repositories]
  REP --> DB[(MySQL)]
```

## Funcionalidades Centrais

- Gestão de alunos e instrutores.
- Gestão de planos, matrículas e status.
- Controle de pagamentos e adimplência.
- Montagem de planos de treino e itens de treino.
- Registro e consulta de frequência.
- Histórico consolidado de aluno.

## Métricas do Projeto

Snapshot técnico da base atual:

- 123 arquivos Java no total (produção + testes).
- 10 controllers REST.
- 10 services.
- 10 repositories.
- 10 entidades JPA.
- 23 classes de teste.
- 70 mapeamentos HTTP anotados em controllers (incluindo rotas-base e endpoints).
- 9 painéis principais na interface Swing (além de dashboard).

## Pré-requisitos

- Java JDK 21+
- MySQL 8+
- Gradle Wrapper (já incluído no projeto)

## Configuração Local

1. Clone:

```bash
git clone https://github.com/Shizuo0/GymManagement.git
cd GymManagement/demo
```

2. Crie o arquivo de ambiente:

```bash
cp .env.example .env
```

3. Configure seu MySQL no `.env`.

4. Execute backend e UI em terminais separados.

## Scripts e Execução

No diretório `demo`:

```bash
# Backend REST
./gradlew bootRun

# Frontend Desktop (Swing)
./gradlew runUI

# Testes
./gradlew test

# Build completo
./gradlew build
```

No Windows (PowerShell/CMD):

```powershell
.\gradlew.bat bootRun
.\gradlew.bat runUI
.\gradlew.bat test
```

## Variáveis de Ambiente

Arquivo: `demo/.env`

```env
DB_URL=jdbc:mysql://127.0.0.1:3306/sistema_gestao_academia
DB_USERNAME=root
DB_PASSWORD=your_password_here
DB_DRIVER=com.mysql.cj.jdbc.Driver

JPA_DDL_AUTO=update
JPA_SHOW_SQL=true
JPA_FORMAT_SQL=true
JPA_DATABASE_PLATFORM=org.hibernate.dialect.MySQLDialect

SERVER_PORT=5000

# Opcionais (padrões entre parênteses)
RATE_LIMIT_ENABLED=true          # (true)
RATE_LIMIT_PER_MINUTE=100        # requisições por minuto por IP (100)
```

## Segurança

- Rate limit por IP (`RateLimitFilter`): 100 requisições por minuto por padrão, 429 com `Retry-After` ao exceder. Em memória, vale para uma instância da API; atrás de proxy, use `server.forward-headers-strategy=native`.
- Headers de segurança equivalentes ao helmet (`SecurityHeadersFilter`): `X-Content-Type-Options`, `X-Frame-Options`, `Content-Security-Policy`, `Referrer-Policy`, `Permissions-Policy`, `Cross-Origin-*` e HSTS em HTTPS.
- Logs sanitizados: o Logback passa toda mensagem e stack trace pelo `LogSanitizer` (CPF, e-mail, senhas, tokens e credenciais em URL são mascarados).
- Acesso a dados só por Spring Data JPA e JPQL com parâmetros nomeados; nenhuma query monta SQL por concatenação.

## Qualidade e Validação

- Validações no backend com Spring Validation.
- Tratamento centralizado de exceções por domínio.
- Suite de testes unitários/integração em `src/test`, incluindo rate limit, headers de segurança e mascaramento de log.
- Um teste de `FrequenciaControllerTest` depende do locale pt-BR (formata `85,50%`); em máquina com locale en, rode com `JAVA_TOOL_OPTIONS="-Duser.language=pt -Duser.country=BR"`.
- DTOs para padronizar payload e reduzir acoplamento.

## Diagramas

### Diagrama Conceitual
![Diagrama Conceitual](diagrams/diagrama_conceitual.png)

### Diagrama de Classes
![Diagrama de Classes](diagrams/diagrama_de_classes.png)

## Autores

- Gigio Moura Melo
- Paulo Shizuo Vasconcelos Tatibana
