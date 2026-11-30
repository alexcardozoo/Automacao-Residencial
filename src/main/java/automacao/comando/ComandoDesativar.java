package automacao.comando;

import automacao.dispositivo.Ativavel;
import automacao.mediator.Reversao;

public class ComandoDesativar implements Comando {

    private final Ativavel alvo;
    private boolean estavaAtivo;
    private Reversao reversao;

    public ComandoDesativar(Ativavel alvo) {
        this.alvo = alvo;
    }

    @Override
    public void executar() {
        estavaAtivo = alvo.isAtivo();
        reversao = alvo.registrarReacoes(alvo::desativar);
    }

    @Override
    public void desfazer() {
        if (estavaAtivo) {
            reversao.desfazer(alvo::ativar);
        }
    }

    @Override
    public String getDescricao() {
        return "desativar " + alvo.getIdentificacao();
    }
}
