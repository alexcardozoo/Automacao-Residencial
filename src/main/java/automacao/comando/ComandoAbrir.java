package automacao.comando;

import automacao.dispositivo.Abrivel;
import automacao.mediator.Reversao;

public class ComandoAbrir implements Comando {

    private final Abrivel alvo;
    private boolean estavaAberto;
    private Reversao reversao;

    public ComandoAbrir(Abrivel alvo) {
        this.alvo = alvo;
    }

    @Override
    public void executar() {
        estavaAberto = alvo.isAberto();
        reversao = alvo.registrarReacoes(alvo::abrir);
    }

    @Override
    public void desfazer() {
        if (!estavaAberto) {
            reversao.desfazer(alvo::fechar);
        }
    }

    @Override
    public String getDescricao() {
        return "abrir " + alvo.getIdentificacao();
    }
}
