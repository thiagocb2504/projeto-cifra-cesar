# 🔐 Cifra de César · Java Swing

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/Swing-interface_gr%C3%A1fica-5382A1?style=flat-square)

Aplicação desktop que criptografa e descriptografa mensagens com a Cifra de César.

Começou como uma atividade da faculdade: analisar um programa que cifrava mensagens **sem informar a chave** e usar lógica para descobrir a chave certa e decodificar o texto. Além do que a atividade pedia, fiz uma interface gráfica em Swing para deixar o uso mais simples.

## Funcionalidades

- Criptografar e descriptografar mensagens
- Escolher a chave de deslocamento
- Converte o texto para maiúsculas e mantém espaços, números e pontuação como estão
- Interface gráfica com Java Swing

## Como funciona

Cada letra é deslocada um número fixo de posições no alfabeto. Com chave 3:

```
A → D   B → E   C → F   ...   X → A   Y → B   Z → C

VENI VIDI VICI  →  YHQL YLGL YLFL
```

Para descriptografar, o deslocamento é feito no sentido contrário. Como só existem 25 chaves possíveis, dá para descobrir a chave de uma mensagem testando todas e vendo qual produz um texto legível.

## Como rodar

Requisito: **Java 8 ou superior**.

```bash
git clone https://github.com/thiagocb2504/projeto-cifra-cesar.git
cd projeto-cifra-cesar
javac -d out src/InterfaceCifraCesar.java
java -cp out InterfaceCifraCesar
```

Ou abra a pasta na sua IDE e execute a classe `InterfaceCifraCesar`.

## O que pratiquei

Programação orientada a objetos · manipulação de strings · aritmética modular · eventos e layout no Swing

---

Feito por [Thiago Brito](https://thiagobrito.is-a.dev) · [LinkedIn](https://www.linkedin.com/in/thiago-da-costa-brito/)
