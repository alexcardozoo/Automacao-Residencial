package automacao.comando;

import automacao.dispositivo.Ligavel;
import automacao.mediator.Reversao;

public class ComandoDesligar implements Comando {

    private final Ligavel alvo;
    private boolean estavaLigado;
    private Reversao reversao;

    public ComandoDesligar(Ligavel alvo) {
        this.alvo = alvo;
    }

    @Override
    public void executar() {
        estavaLigado = alvo.isLigado();
        reversao = alvo.registrarReacoes(alvo::desligar);
    }

    @Override
    public void desfazer() {
        if (estavaLigado) {
            reversao.desfazer(alvo::ligar);
        }
    }

    @Override
    public String getDescricao() {
        return "desligar " + alvo.getIdentificacao();
    }
}
