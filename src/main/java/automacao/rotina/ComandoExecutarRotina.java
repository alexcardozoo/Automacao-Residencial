package automacao.rotina;

import automacao.comando.Comando;

import java.util.Optional;

public class ComandoExecutarRotina implements Comando {

    private final RotinaAutomatica rotina;
    private Optional<Comando> execucao = Optional.empty();

    public ComandoExecutarRotina(RotinaAutomatica rotina) {
        this.rotina = rotina;
    }

    @Override
    public void executar() {
        execucao = rotina.executar();
    }

    @Override
    public void desfazer() {
        execucao.ifPresentOrElse(rotina::desfazer, () -> rotina.log("nada para desfazer"));
        execucao = Optional.empty();
    }

    @Override
    public String getDescricao() {
        return "executar rotina " + rotina.getNome();
    }
}
