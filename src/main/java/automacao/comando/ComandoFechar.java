package automacao.comando;

import automacao.dispositivo.Abrivel;
import automacao.mediator.Reversao;

public class ComandoFechar implements Comando {

    private final Abrivel alvo;
    private boolean estavaAberto;
    private Reversao reversao;

    public ComandoFechar(Abrivel alvo) {
        this.alvo = alvo;
    }

    @Override
    public void executar() {
        estavaAberto = alvo.isAberto();
        reversao = alvo.registrarReacoes(alvo::fechar);
    }

    @Override
    public void desfazer() {
        if (estavaAberto) {
            reversao.desfazer(alvo::abrir);
        }
    }

    @Override
    public String getDescricao() {
        return "fechar " + alvo.getIdentificacao();
    }
}
