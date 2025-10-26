## Sistema de Grafos - Gerenciamento de Arquivos de Grafos e Resolução de Menores Caminhos

Trabalho de faculdade da matéria de Resolução de Problemas Estruturados II, do professor Matheus Leandro Ferreira (UNESC)

Aluno Guilherme Conti Machado

=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-

## Funcinamento do Sistema

O programa cria automaticamente uma paste base na raiz do armazenamento (C:\Teste), a pasta de sucesso (C:\Teste\Processado), de erro (C:\Teste\NaoProcessado) e de configuracao (C:\Teste\Configuracao), junto com dois arquivos txt para persistencia de dados (cofig.txt e primeira_vez.txt).

Rodando o programa, caso seja a primeira vez, o sistema abre na tela de configuração, permitindo escolher os caminhos das pastas e se vai ter ou não a funcionalidade de 'rota autumática'.

Salvo as configurações, o sistema vai para a tela Visivel. Aqui o usuário pode adicionar manualmente um arquivos e processa-lo ou jogar os arquivos 'rotaNN.txt', contendo os grafos, na pasta base escolhida na configuração, para serem processados automaticamente se a rota automática estiver ligada.

O sistema utiliza o algoritmo de Dijstra para encontrar o menor caminho.

Processado os grafos desejados, o usuário pode salvar os resultados em um arquivo txt.

=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-

## Modelo de Grafo

O sistema processado os grafos corretos para a pasta 'Processado' e os errados para a pasta 'NaoProcessado'.

Exemplo de arquivo rotaNN.txt
```
000400055
01A=B
01A=C
01B=D
01C=D
02A;B=10
02A;C=05
02B;D=25
02C;D=15
09RC=04;RP=04;0055
```
=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-

## Configuração e Execução

Compilação do projeto: javac *.java

Rodar: java Main