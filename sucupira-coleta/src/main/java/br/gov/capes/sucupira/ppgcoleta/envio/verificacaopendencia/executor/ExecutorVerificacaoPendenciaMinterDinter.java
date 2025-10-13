package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import static br.gov.capes.arq.util.ValidatorUtil.validateRequired;

import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.MinterDinterColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

public class ExecutorVerificacaoPendenciaMinterDinter extends AbstractExecutorVerificacaoPendencia {

    @Inject
    private MinterDinterColetaDao minterDinterColetaDao;

    @Override
    public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
        this.categoria = ECategoriaVerificacaoPendencia.MINTERDINTER;
        this.parametros = parametros;
        this.observer = observer;
    }

    @Override
    public void executarVerificacao() {
        List<ProgramaMinterDinter> listaProgramasMinterDinter = minterDinterColetaDao.findByAnoProgramaIes(getAnoBaseCalendario(), getIdPrograma(), getIdInstituicaoEnsinoRede());

        for (ProgramaMinterDinter programaMinterDinter : listaProgramasMinterDinter) {
            Pendencia pendencia = criarPendencia(programaMinterDinter.getDescricao().toUpperCase(), programaMinterDinter.getProgramaIes().getInstituicaoEnsino().getSgInstituicaoEnsino(), programaMinterDinter);

            validaDadosObrigatoriosMinterDinter(programaMinterDinter, pendencia);

            addPendencia(pendencia);
        }
    }

    private void validaDadosObrigatoriosMinterDinter(ProgramaMinterDinter programaMinterDinter, Pendencia pendencia) {
        ListaMensagens erros = new ListaMensagens();

        validateRequired(programaMinterDinter.getTipoPrograma(), "Tipo do Projeto", erros);
        validateRequired(programaMinterDinter.getProgramaIes().getInstituicaoEnsino(), "Instituição Promotora", erros);
        validateRequired(programaMinterDinter.getCoordenadorAtual(), "Coordenador do Projeto na Instituição Promotora", erros);

        if (validateRequired(programaMinterDinter.getDetalhamento(), "Detalhamento", erros)) {
            //validateRequired(programaMinterDinter.getDetalhamento().getInicioPrevisto(), "Data de Início Previsto", erros);
            validateRequired(programaMinterDinter.getDetalhamento().getFimPrevisto(), "Data de Fim Previsto", erros);

            validateRequired(programaMinterDinter.getDetalhamento().getMunicipio(), "Municipio de execução do projeto", erros);
            validateRequired(programaMinterDinter.getDetalhamento().getMunicipio().getUf(), "Estado de execução do projeto", erros);

            validateRequired(programaMinterDinter.getDetalhamento().getNumeroVagasPrevisto(), "Número de vagas previsto", erros);
            validateRequired(programaMinterDinter.getDetalhamento().getPlanoAcademico(), "Plano Acadêmico", erros);
            validateRequired(programaMinterDinter.getDetalhamento().getInfraestrutura(), "Infraestrutura", erros);
            validateRequired(programaMinterDinter.getDetalhamento().getCronograma(), "Cronograma de Atividades", erros);
        }

        if (validateRequired(programaMinterDinter.getInstituicoes(), "Instituição Receptora", erros)) {
            for (MinterDinterInstituicao minterDinterInstituicao : programaMinterDinter.getInstituicoes()) {
                validateRequired(minterDinterInstituicao.getInstituicao(), "Instituição Receptora", erros);
                validateRequired(minterDinterInstituicao.getCoordenadorAtual(), "Coordenador na Instituição Receptora", erros);
            }
        }

        if(!erros.isEmpty())
            pendencia.addMensagemErro("Há dados obrigatórios que não foram informados.");
    }
}