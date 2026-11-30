package automacao.dispositivo;

import automacao.mediator.Reversao;

public interface Controlavel {

    String getIdentificacao();

    Reversao registrarReacoes(Runnable acao);
}
