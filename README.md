# Relatório Técnico: Análise Estrutural e Teste de Caixa Branca

## 1. Introdução
Este relatório documenta a análise estrutural completa realizada sobre o componente de autenticação de usuários escrito em linguagem Java. O objetivo principal da atividade é aplicar os conceitos práticos de Teste de Caixa Branca, validação estática de vulnerabilidades e levantamento do fluxo lógico do código-fonte para mitigar gargalos operacionais e falhas de segurança críticas antes da subida em ambiente de produção.

## 2. Análise Estática do Código
Durante a varredura e inspeção estática do código original, foram identificadas diversas falhas graves que afetavam a estabilidade e a segurança da aplicação:
* **Vulnerabilidade de SQL Injection:** O ponto mais crítico era a concatenação direta de variáveis na string SQL (`sql += "where login = " + "'"`). Isso permitia que atacantes burlassem a autenticação inserindo comandos maliciosos nos inputs.
* **Vazamento de Recursos (Memory Leak):** Os objetos de conexão JDBC (`Connection`, `Statement` e `ResultSet`) eram abertos mas nunca fechados. Em produção, isso esgotaria o pool de conexões do banco rapidamente, derrubando o sistema.
* **Tratamento de Exceções Inexistente:** Os blocos `catch` encontravam-se vazios. Ocultar exceções impossibilita o rastreio e debug do sistema quando ocorrem erros de infraestrutura.
* **Segurança de Credenciais:** Informações confidenciais de login do banco de dados estavam expostas diretamente no código (*hardcoded*).

## 3. Grafo de Fluxo
Abaixo está representado o mapeamento lógico das decisões estruturais do método refatorado:
<img width="726" height="1018" alt="GRAFO FLUXO drawio" src="https://github.com/user-attachments/assets/eaccab93-7db3-4c4a-bd41-8471358deea4" />*

## 4. Complexidade Ciclomática
Para validar se a cobertura de testes cobre todos os desvios lógicos do sistema, aplicamos a métrica da complexidade através do cálculo do grafo gerado:
* **Fórmula:** $V(G) = E - N + 2P$
* **Onde:** $E$ (Arestas) = 10, $N$ (Nós) = 9, $P$ (Componentes) = 1
* **Cálculo:** $V(G) = 10 - 9 + 2 = 3$

O resultado confirma a existência de **3 caminhos básicos independentes** que exigem cobertura de testes.

## 5. Caminhos Básicos
* **Caminho 1 (Falha de Infraestrutura):** Nós `1 -> 2 -> 3`. Acontece se o banco de dados estiver inacessível, fazendo o método retornar `false` prematuramente.
* **Caminho 2 (Credenciais Incorretas):** Nós `1 -> 2 -> 4 -> 5 -> 8 -> 9`. Ocorre quando a query é executada de forma limpa, mas o usuário não é encontrado, forçando a limpeza de memória no bloco `finally` e retornando `false`.
* **Caminho 3 (Autenticação com Sucesso):** Nós `1 -> 2 -> 4 -> 5 -> 6 -> 8 -> 9`. Fluxo principal onde os dados coincidem com os registros, o acesso é liberado e os recursos são encerrados de forma segura.

## 6. Melhorias Implementadas
O código passou por uma refatoração profunda mantendo a compatibilidade com a atividade:
1. **Substituição por PreparedStatement:** Eliminou-se a brecha de injeção de comandos SQL parametrizando as entradas de dados.
2. **Introdução do Bloco Finally:** Garante o encerramento seguro e obrigatório dos objetos `Connection`, `PreparedStatement` e `ResultSet`, bloqueando vazamentos de recursos mesmo diante de exceções inesperadas.
3. **Encapsulamento de Escopo:** Retirada das variáveis globais `nome` e `result` do topo da classe, transformando-as em escopos locais e controlados do método.
4. **Log Mínimo de Exceções:** Inclusão de mensagens informativas nos blocos `catch` para permitir diagnóstico ágil de eventuais problemas de execução.

## 7. Conclusão
A execução desta atividade evidenciou que garantir apenas o funcionamento externo do software (Caixa Preta) é insuficiente para o desenvolvimento profissional. A análise interna (Caixa Branca) revelou defeitos estruturais latentes que poderiam comprometer a segurança dos dados da empresa e a escalabilidade do servidor. A revisão estática combinada com a modelagem matemática do fluxo lógico capacita o desenvolvedor a blindar o código fonte contra vulnerabilidades severas, elevando o patamar de confiabilidade e qualidade do produto final.
---

## ✒️ Autor
**THIAGO**
