package automacao.comando;

import automacao.dispositivo.Ativavel;
import automacao.mediator.Reversao;

public class ComandoAtivar implements Comando {

    private final Ativavel alvo;
    private boolean estavaAtivo;
    private Reversao reversao;

    public ComandoAtivar(Ativavel alvo) {
        this.alvo = alvo;
    }

    @Override
    public void executar() {
        estavaAtivo = alvo.isAtivo();
        reversao = alvo.registrarReacoes(alvo::ativar);
    }

    @Override
    public void desfazer() {
        if (!estavaAtivo) {
            reversao.desfazer(alvo::desativar);
        }
    }

    @Override
    public String getDescricao() {
        return "ativar " + alvo.getIdentificacao();
    }
}
