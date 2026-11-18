# 🏙️ CidadeAtiva

> **Plataforma de Gestão de Denúncias e Problemas Urbanos**  
> Conectando cidadãos e a gestão pública para um acompanhamento transparente e eficiente de ocorrências urbanas.

---

## 📋 Sobre o Projeto

O **CidadeAtiva** é uma plataforma baseada em **API REST** desenvolvida para facilitar o registro, a classificação, o encaminhamento e o acompanhamento de problemas urbanos. O objetivo central é centralizar o fluxo de denúncias — como buracos nas vias, falta de iluminação, acúmulo de lixo e vazamentos — garantindo que cada demanda chegue ao órgão responsável e que o cidadão possa acompanhar todo o ciclo até a resolução.

### 🎯 Ficha Técnica
* **Domínio:** Gestão de denúncias e problemas urbanos
* **Tipo:** Plataforma Web / API REST
* **Público-alvo:** Cidadãos e gestores públicos/órgãos responsáveis
* **Escopo Inicial:** Registro, classificação, gestão, encaminhamento e acompanhamento de ocorrências

---

## ⚙️ Fluxo Funcional

O ciclo de vida de uma ocorrência dentro da plataforma segue as seguintes etapas:

```text
[Registro] ➔ [Classificação] ➔ [Gestão/Priorização] ➔ [Encaminhamento] ➔ [Acompanhamento] ➔ [Resolução]
```

### Principais Categorias de Ocorrências
* 🕳️ **Buracos:** Danos no pavimento de vias públicas e calçadas.
* 💡 **Falta de iluminação:** Pontos de luz quebrados, queimados ou ausentes.
* 🗑️ **Acúmulo de lixo:** Descarte irregular e concentração de resíduos.
* 💧 **Vazamentos:** Ocorrências relacionadas às redes de água e esgoto.
* 📌 **Outros problemas:** Categorias adicionais configuráveis conforme a necessidade do município.

---

## 🏗️ Arquitetura de Software

A aplicação é estruturada em **camadas** para garantir a separação de responsabilidades, facilitando a manutenção, a realização de testes e a evolução contínua do sistema.

```text
Cliente ➔ API REST ➔ Controller ➔ Service (Regras de Negócio) ➔ Repository ➔ Banco de Dados
```

| Camada | Responsabilidade |
| :--- | :--- |
| **Controllers** | Receber requisições HTTP, validar entradas básicas e expor os endpoints da API REST. |
| **Services (Regras de Negócio)** | Executar a lógica central da aplicação, validações complexas e regras de domínio. |
| **Repository (Acesso a Dados)** | Realizar a persistência, atualizações e consultas otimizadas no banco de dados. |
| **Banco de Dados** | Armazenar dados de cidadãos, denúncias, categorias, órgãos responsáveis, status e históricos. |

---

## 🗄️ Modelo de Dados Inicial

A estrutura de dados foi projetada para rastrear todo o histórico e os responsáveis por cada ocorrência:

* **Cidadão:** Identificação, dados de contato, credenciais de acesso e situação do cadastro.
* **Denúncia:** Título, descrição, categoria, localização geográfica/endereço, nível de prioridade, status atual e datas de registro/atualização.
* **Categoria:** Nome, descrição e situação (ativa/inativa).
* **Órgão Responsável:** Identificação do departamento/secretaria, contato e situação.
* **Histórico da Denúncia:** Registro cronológico contendo status, observações da gestão e data de cada alteração.

### Relacionamentos Principais
* Um **Cidadão** pode registrar várias **Denúncias** (`1:N`).
* Uma **Categoria** classifica várias **Denúncias** (`1:N`).
* Um **Órgão Responsável** atende várias **Denúncias** (`1:N`).
* Uma **Denúncia** possui vários registros de **Histórico** (`1:N`).

---

## 🛡️ Atributos de Qualidade

* **📈 Escalabilidade:** Projetado para iniciar em bairros específicos e expandir para cidades inteiras ou múltiplos municípios, suportando aumento de usuários simultâneos e volume de dados sem necessidade de reconstrução da arquitetura.
* **🟢 Disponibilidade:** Foco na alta disponibilidade das operações críticas (registro e consulta), contando com estratégias de backup, recuperação de falhas e integridade de dados.
* **⚡ Desempenho:** Implementação de paginação, consultas otimizadas e indexação estratégica em campos de busca frequente (status, categoria, bairro e data).
* **🔧 Manutenibilidade:** Baixo acoplamento entre camadas, permitindo adicionar novos órgãos, categorias e regras sem impactar o restante da aplicação.

---

## 💼 Modelo de Negócio (SaaS)

O **CidadeAtiva** opera no modelo **Software as a Service (SaaS)**, sendo gratuito para o cidadão e contratado por prefeituras, órgãos públicos ou concessionárias de serviços urbanos.

### Estrutura de Planos
| Plano | Escopo e Recursos |
| :--- | :--- |
| **Básico** | Operação inicial, cobertura de bairros limitados e recursos essenciais de gestão. |
| **Municipal** | Cobertura ampla da cidade, maior volume de ocorrências e acesso a relatórios. |
| **Enterprise** | Suporte a múltiplas cidades/unidades, integrações via API, alta capacidade e suporte dedicado. |

*Nota: A plataforma prevê evolução para uma arquitetura **Multi-Tenant**, permitindo atender diversos municípios em uma mesma infraestrutura com total isolamento lógico dos dados.*

---

## 🚀 Evoluções Futuras (Roadmap)

- [ ] Adição dinâmica de novas categorias de problemas e órgãos responsáveis.
- [ ] Filtros avançados de busca e geolocalização.
- [ ] Painéis de indicadores (Dashboards) e relatórios analíticos para gestores.
- [ ] Integrações com sistemas externos governamentais via API.
- [ ] Suporte nativo a arquitetura Multi-Tenant para expansão intermunicipal.
