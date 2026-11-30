# 🔐 Cifra de César · Java Swing

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/Swing-interface_gr%C3%A1fica-5382A1?style=flat-square)

Aplicação desktop que criptografa e descriptografa mensagens com a Cifra de César.

Começou como uma atividade da faculdade: analisar um programa que cifrava mensagens **sem informar a chave** e usar lógica para descobrir a chave certa e decodificar o texto. Além do que a atividade pedia, fiz uma interface gráfica em Swing para deixar o uso mais simples.

![Modo cifrar e decifrar](docs/tela-cifrar.png)

## Funcionalidades

- **Cifrar e decifrar ao vivo:** o resultado aparece enquanto você digita
- **Chave de 1 a 25** com controle deslizante, botões − / + e setas do teclado
- **Mapa das letras:** mostra como cada letra vira outra com a chave atual e destaca as letras do seu texto
- **Descobrir chave (força bruta):** testa as 25 chaves e ordena as tentativas pela que mais parece português, usando a frequência das letras e palavras comuns
- Copiar o resultado, colar, limpar e usar o resultado como nova entrada (com a operação invertida)
- Converte o texto para maiúsculas e remove acentos (Á → A, Ç → C). Espaços, números e pontuação ficam como estão
- Tema escuro, foco visível e atalhos de teclado

![Modo descobrir chave](docs/tela-descobrir-chave.png)

### Atalhos

| Atalho | Ação |
|---|---|
| `Ctrl+1` / `Ctrl+2` | Alterna entre "Cifrar e decifrar" e "Descobrir chave" |
| `Ctrl+Shift+C` | Copia o resultado |
| `Ctrl+Shift+X` | Usa o resultado como entrada e inverte a operação |
| `Enter` ou duplo clique na lista | Abre a tentativa selecionada no modo de decifrar |

## Como funciona

Cada letra é deslocada um número fixo de posições no alfabeto. Com chave 3:

```
A → D   B → E   C → F   ...   X → A   Y → B   Z → C

VENI VIDI VICI  →  YHQL YLGL YLFL
```

Para descriptografar, o deslocamento é feito no sentido contrário. Como só existem 25 chaves possíveis, dá para descobrir a chave de uma mensagem testando todas e vendo qual produz um texto legível.

O modo **Descobrir chave** faz isso automaticamente: para cada tentativa, compara a frequência das letras com a do português (teste qui-quadrado) e conta quantas palavras comuns aparecem ("DE", "QUE", "NAO"...). A tentativa com a melhor pontuação vai para o topo. Em textos muito curtos o palpite pode errar, por isso todas as 25 tentativas continuam na lista.

## Como rodar

Requisito: **Java 8 ou superior**.

```bash
git clone https://github.com/thiagocb2504/projeto-cifra-cesar.git
cd projeto-cifra-cesar
javac -encoding UTF-8 -d out src/*.java
java -cp out InterfaceCifraCesar
```

Ou abra a pasta na sua IDE e execute a classe `InterfaceCifraCesar`.

## Estrutura

| Arquivo | O que faz |
|---|---|
| `src/CifraCesar.java` | Lógica da cifra e da quebra por força bruta, sem nada de interface |
| `src/InterfaceCifraCesar.java` | Janela principal, os dois modos e os atalhos |
| `src/Componentes.java` | Componentes Swing desenhados à mão (botões, abas, caixas de texto, mapa das letras) |
| `src/Tema.java` | Cores, fontes e medidas do tema escuro |

## O que pratiquei

Programação orientada a objetos · manipulação de strings · aritmética modular · análise de frequência · eventos, layout e componentes personalizados no Swing

---

Feito por [Thiago Brito](https://thiagobrito.is-a.dev) · [LinkedIn](https://www.linkedin.com/in/thiago-da-costa-brito/)
