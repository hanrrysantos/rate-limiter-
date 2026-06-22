# Ecossistema de limitação de taxa dinâmica com Spring Boot, Redis e Docker

[![Java Version](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Redis](https://img.shields.io/badge/Redis-7.x-red.svg)](https://redis.io/)
[![Flyway](https://img.shields.io/badge/Flyway-Enabled-blue.svg)](https://flywaydb.org/)

Este projeto implementa uma solução de **Rate-Limiting Dinâmico por API Key** utilizando o algoritmo de Janela Fixa (Fixed Window). O principal objetivo é proteger microsserviços e APIs públicas contra abusos de requisições, picos de tráfego indesejados (DDoS) e web scraping, além de fornecer a fundação técnica para monetização de planos (Bronze, Gold, Platinum).

---

## Arquitetura e Decisões de Design

A arquitetura foi desenhada baseando-se no padrão de **Escudo de Infraestrutura**, separando dados consistentes/frios de dados voláteis de alta performance.

* **Filtro Interceptor (`OncePerRequestFilter`):** Toda requisição pública é interceptada na entrada da aplicação. O filtro extrai a `X-API-KEY` do header antes mesmo de tocar em qualquer Controller ou lógica de negócio.
* **Redis Reativo como Portaria (RAM):** A contagem e expiração das requisições dentro do minuto atual ocorrem na memória RAM através do Redis. Isso garante operações atômicas (`INCR` e `EXPIRE`) com latência quase nula.
* **PostgreSQL como Fonte da Verdade (Disco):** O banco relacional armazena os dados cadastrais dos clientes e as regras dos planos. Ele fica protegido pelo Redis, sendo consultado apenas no fluxo administrativo ou quando a chave é validada pela primeira vez.
* **Flyway & Docker Compose:** Todo o ecossistema é orquestrado e automatizado, garantindo migrations de banco versionadas e infraestrutura imutável e idêntica entre desenvolvimento e produção.

---

## Resultados do Teste de Carga (k6)

Para provar a resiliência da arquitetura sob estresse brutal, foi executado um teste de carga simulando **50 usuários simultâneos** batendo na API sem parar durante **30 segundos** (Roteiro em `teste-carga.js`).

### Métricas Obtidas:
* **Vazão (Throughput):** **+66.900 requisições processadas** com sucesso em 30 segundos, mantendo uma média de **~2.220 requisições por segundo**.
* **Latência Média Geral (`http_req_duration`):** Apenas **2.39 milissegundos**.
* **Precisão do Bloqueio:** O sistema garantiu exatamente as primeiras 5 requisições com HTTP 200 (Plano Bronze) e barrou com precisão matemática as outras **66.922 requisições excedentes com HTTP 429 (Too Many Requests)**.
* **Proteção do PostgreSQL:** O banco de dados relacional sofreu **zero degradação**, pois as requisições abusivas gastavam menos de 1ms para serem rejeitadas diretamente na camada de cache em memória.

---

## Tecnologias Utilizadas

* **Java 21** 
* **Spring Boot 3.x** (Web, Data JPA, Data Redis)
* **Redis** (Banco NoSQL em memória)
* **PostgreSQL** (Banco Relacional)
* **Flyway** (Database Migrations)
* **MapStruct** (Mapeamento de DTOs)
* **Docker & Docker Compose** (Containerização)
* **k6** (Ferramenta de Teste de Carga feita em Go)

---

## Como Executar o Projeto

### Pré-requisitos:
* Docker e Docker Compose instalados.

### 1. Clonar o repositório 
Pegar url do repositório e clonar 
```bash
git clone https://github.com/hanrrysantos/rate-limiter-.git
```

### 2. Subir a Infraestrutura
Na raiz do projeto, execute o comando abaixo para compilar a aplicação e subir todos os containers (Banco, Redis e API):
```bash
cd rate-limiting
docker compose up --build -d
```

### 3. Cadastrar um Cliente (Fluxo Admin)
Faça uma requisição POST para http://localhost:8080/api/v1/admin/clients enviando o JSON abaixo para associar a empresa ao plano Bronze (ID 1, limite de 5 req/min):
```bash
{
  "nameEnterprise": "Dev Corp",
  "planId": 1
}
```

### 4. Executar o Teste de Carga
Para replicar as métricas de estresse de 66k requisições utilizando o PowerShell, mude a chave dentro do arquivo teste-carga.js e execute:
```bash
Get-Content teste-carga.js | docker run --rm -i --network=host grafana/k6 run -
```

Desenvolvido por Hanrry Santos - Estudante de Engenharia de Software da UEPA.
