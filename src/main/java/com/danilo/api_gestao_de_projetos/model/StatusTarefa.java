package com.danilo.api_gestao_de_projetos.model;


/*
    - Enum significa enumeração
    - Nesse contexto StatusTarefa só pode ser um desses 3 (pendente, em andamento ou concluída)
    - Com enum o código obriga a escolher uma das opções declaradas, evitando erro.
    - exemplo: se fosse 'string' alguém poderia escrever pendr'e'nte ou in_andamento (estaria incorreto)
*/

public enum StatusTarefa {
    PENDENTE,
    EM_ANDAMENTO,
    CONCLUIDA
}

/*
   1 - PENDENTE
        - Quer dizer que ainda não foi iniciada
        - exemplo: 'estudar spring boot' foi criada mas ninguem iniciou e muito menos finalizou
   2 - EM_ANDAMENTO
        - Significa que alguém já iniciou mas ainda não finalizou
        - exemplo: 'estudar spring boot' alguém já está executando
   3 - CONCLUIDA
        - A tarefa já finalizou
        - exemplo: 'estudar spring boot' alguém iniciou, executou e agora finalizou

        * CONCLUSÃO *

        O status só pode ser um dos valores do enum.
    Se você tentar tarefa.setStatus("Começada"), o compilador já avisa: "Valor inválido".
*/