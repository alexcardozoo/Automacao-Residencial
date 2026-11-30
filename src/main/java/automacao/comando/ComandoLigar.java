package automacao.comando;

import automacao.dispositivo.Ligavel;
import automacao.mediator.Reversao;

public class ComandoLigar implements Comando {

    private final Ligavel alvo;
    private boolean estavaLigado;
    private Reversao reversao;

    public ComandoLigar(Ligavel alvo) {
        this.alvo = alvo;
    }

    @Override
    public void executar() {
        estavaLigado = alvo.isLigado();
        reversao = alvo.registrarReacoes(alvo::ligar);
    }

    @Override
    public void desfazer() {
        if (!estavaLigado) {
            reversao.desfazer(alvo::desligar);
        }
    }

    @Override
    public String getDescricao() {
        return "ligar " + alvo.getIdentificacao();
    }
}
