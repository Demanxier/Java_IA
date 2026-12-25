# Java IA — Assistente de Locação Corporativa com LangChain4j e Gemini

![Java](https://img.shields.io/badge/Java-21-007396?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![LangChain4j](https://img.shields.io/badge/LangChain4j-1.0.1-1A73E8?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-blue?style=flat-square)

API em Spring Boot integrada ao **Google Gemini** usando **LangChain4j** para simular o atendimento de uma locadora corporativa de veículos.

A ideia aqui foi testar **Tool Calling (Function Calling)** na prática com Java: quando o usuário faz uma pergunta informativa (documentação, políticas, categorias), o modelo responde direto; quando pede preço ou cotação, o próprio Gemini decide chamar o método Java anotado com `@Tool` para fazer a conta com os valores reais de diária e seguro, sem inventar número.

## Como funciona por baixo dos panos

```mermaid
flowchart LR
    C["Cliente HTTP"] -->|"POST /api/assistant"| CTRL["AssistantController"]
    CTRL --> SVC["AssistentAiService"]
    SVC <-->|"Prompt + Schema das Tools"| LLM["Google Gemini"]
    SVC -->|"Chamada de ferramenta (@Tool)"| TOOL["AssistentTools"]
    TOOL -->|"Cálculo exato (diária + seguro)"| SVC
```

Regras embutidas no prompt e na ferramenta (`AssistentTools`):
- **Categorias aceitas:** `economico` (R$ 150/dia + 5% seguro), `suv` (R$ 280/dia + 8% seguro) e `premium` (R$ 420/dia + 12% seguro).
- **Normalização e validação:** trata acentuação (ex.: `"econômico"`), categoria inexistente e número de dias inválido.
- **Guardrail de domínio:** perguntas fora do contexto de locação corporativa são recusadas pelo assistente.

## Stack

- **Java 21** + **Maven**
- **Spring Boot 3.5** (`spring-boot-starter-web`)
- **LangChain4j 1.0.1** (`langchain4j`, `langchain4j-google-ai-gemini`)
- **JUnit 5 / AssertJ** para testes unitários

## Como rodar localmente

### Pré-requisitos
- JDK 21+
- Maven 3.9+
- Uma chave de API do [Google AI Studio](https://aistudio.google.com/)

### Passo a passo

```bash
git clone https://github.com/Demanxier/Java_IA.git
cd Java_IA

export GEMINI_API_KEY="sua_chave_aqui"
# Opcional (padrão: gemini-2.5-flash)
export GEMINI_MODEL="gemini-2.5-flash"

mvn spring-boot:run
```

A aplicação sobe em `http://localhost:8080`.

## Testando o endpoint

**1. Pergunta informativa (não aciona a tool):**
```bash
curl -X POST http://localhost:8080/api/assistant \
  -H "Content-Type: text/plain" \
  -d "Quais categorias de veículos vocês trabalham?"
```

**2. Pedido de cotação (aciona `calculateQuotation`):**
```bash
curl -X POST http://localhost:8080/api/assistant \
  -H "Content-Type: text/plain" \
  -d "Quanto fica alugar um SUV por 4 dias?"
```

## Rodando os testes

```bash
mvn test
```

## Estrutura

```text
src/
├── main/
│   ├── java/com/demanxier/JavaIA/
│   │   ├── JavaIaApplication.java
│   │   ├── AssistantConfig.java       # Configuração do modelo Gemini e AiServices
│   │   ├── AssistantController.java   # Endpoint POST /api/assistant
│   │   ├── AssistentAiService.java    # Interface declarativa com @SystemMessage
│   │   └── AssistentTools.java        # Regra de cálculo exposta via @Tool
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/demanxier/JavaIA/
        ├── JavaIaApplicationTests.java
        └── AssistentToolsTest.java
```

## Próximos passos possíveis

- Trocar a tabela em memória de `AssistentTools` por consulta real em banco de dados.
- Adicionar memória de conversa (`ChatMemory`) por sessão de usuário.
- Retornar JSON estruturado com DTO em vez de `String` pura.

## Licença

MIT — veja o arquivo [LICENSE](LICENSE).
