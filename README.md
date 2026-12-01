# LP2 Final Project - RPG Adventure API

API REST em Spring Boot com combate, inventário, quests e uma
árvore de decisão (árvore binária) para a narrativa.

## Equipe
- Álvaro Barbosa Filho - 20250028947
- Gabriel Brandão Vilar - 20250035487
- Luiz Renan da Silva Pontes - 20250031601
- Pedro Lucio de Azevedo - 20250036831

## A história

Você é **Arthur**, um aventureiro que chega a uma floresta sombria (*Dark Forest*)
onde a trilha se divide: de um lado, a entrada de uma caverna; do outro, ruínas
antigas. Cada escolha (esquerda ou direita) leva a um novo cenário da **árvore
binária de decisões**: a caverna esconde um goblin na *Goblin Lair* ou uma saída
segura (*Safe Retreat*); as ruínas levam a uma cripta com um esqueleto
(*Skeleton Crypt*) ou à saída das ruínas (*Ruins Exit*). Nos cenários com
inimigo, o `POST /combat/attack` luta contra ele. Pelo caminho dá para usar
poções, filtrar o inventário por raridade e trocar de personagem
(Adventurer, Warrior ou Mage), cada um com um ataque diferente (polimorfismo).

## Requisitos
- Java 17 ou superior
- Maven Wrapper incluído no repositório. O primeiro uso precisa de acesso ao Maven Central.

## Como executar

Na raiz do repositório:

```bash
./mvnw spring-boot:run          # Linux/macOS e PowerShell
mvnw.cmd spring-boot:run        # Prompt de Comando (Windows)
```

A API fica disponível em `http://localhost:8080`. O estado do jogo fica em memória:
para voltar ao início, reinicie a aplicação (ou use `POST /adventure/reset`).

## Como rodar os testes

```bash
./mvnw test
```

Os testes cobrem ataques (dano, polimorfismo e ataque a alvo morto), cura com
`Potion` (limite de 100 HP e `ItemNotFoundException`), a navegação da árvore
binária e a criação de personagens pela API.

## Endpoints

### Aventureiro (`/adventurer`)
| Método | Rota | Descrição |
|---|---|---|
| GET | /adventurer/status | Aventureiro ativo |
| GET | /adventurer | Lista todos os aventureiros |
| GET | /adventurer/alive | Lista só os vivos (Stream) |
| GET | /adventurer/{name} | Busca por nome |
| POST | /adventurer | Cria e ativa um aventureiro. Body: `{"name","coins","characterClass"}` com `characterClass` = `ADVENTURER` (padrão), `WARRIOR` ou `MAGE` |
| POST | /adventurer/select/{name} | Troca o aventureiro ativo |

### Combate e itens
| Método | Rota | Descrição |
|---|---|---|
| POST | /combat/attack | Um turno: o ativo ataca o inimigo e o inimigo contra-ataca |
| POST | /items/use/{itemName} | Usa um item do inventário (ex.: `Potion of Health`) |

### Inventário (`/inventory`)
| Método | Rota | Descrição |
|---|---|---|
| GET | /inventory | Inventário completo |
| GET | /inventory/get | Conjunto de itens |
| POST | /inventory/add?quantity=1 | Adiciona item (body JSON do item) |
| POST | /inventory/remove?quantity=1 | Remove item (body JSON do item) |
| POST | /inventory/has | Diz se o item existe (body JSON do item) |
| GET | /inventory/filter?rarity=RARE | Filtra por raridade (Stream) |

### Missões (`/quests`)
| Método | Rota | Descrição |
|---|---|---|
| POST | /quests | Cadastra uma missão (body JSON) |
| POST | /quests/accept/{title} | Aceita a missão |
| GET | /quests/{title} | Consulta a missão |
| POST | /quests/complete/{title} | Conclui e entrega a recompensa |

### Árvore de decisões (`/adventure`)
| Método | Rota | Descrição |
|---|---|---|
| GET | /adventure/current | Cenário atual |
| POST | /adventure/choose/left | Caminho da esquerda |
| POST | /adventure/choose/right | Caminho da direita |
| POST | /adventure/reset | Volta à Dark Forest |

### Erros
Os erros saem em JSON (`timestamp`, `status`, `error`, `message`) pelo
`GlobalExceptionHandler`: 404 para item ou personagem inexistente e 400 para
escolha inválida na árvore, estado inválido ou argumento inválido.

## Collection do Postman

O arquivo `docs/lp2-rpg-api.postman_collection.json` tem o roteiro da
demonstração. Para usar: suba a API, abra o Postman, clique em **Import**,
selecione o arquivo e execute as requisições em ordem (a variável `baseUrl`
já aponta para `http://localhost:8080`). Reinicie a API antes de repetir o roteiro.
