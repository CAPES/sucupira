package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import static br.gov.capes.arq.util.CalendarUtil.descartarHoras;
import static br.gov.capes.arq.util.ValidatorUtil.validateRequired;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DiscenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DocenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ParticipanteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.PosDocColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.EnvioColetaHelper;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

public class ExecutorVerificacaoPendenciaPosDoc extends AbstractExecutorVerificacaoPendencia {

    @Inject
    private PosDocColetaDao posDocColetaDao;

    @Inject
    private DiscenteColetaDao discenteColetaDao;

    @Inject
    private DocenteColetaDao docenteColetaDao;

    @Inject
    private ParticipanteColetaDao participanteColetaDao;

    @Inject
    private DadosColetaDao dadosColetaDao;

    @Override
    public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
        this.categoria = ECategoriaVerificacaoPendencia.POSDOC;
        this.parametros = parametros;
        this.observer = observer;
    }

    @Override
    public void executarVerificacao() {
        List<PosDoc> listaPosDoc = posDocColetaDao.findGeral(getAnoBaseCalendario(), getIdPrograma(), getIdInstituicaoEnsinoRede());

        if (isNotEmpty(listaPosDoc)) {
            List<Long> idsPessoa = new ArrayList<>();

            for (PosDoc posDoc : listaPosDoc)
                idsPessoa.add(posDoc.getPessoa().getId());
            
        	
            Map<Pessoa, List<Pair<Date, Date>>> posDocDiscente = discenteColetaDao.findDiscentes(idsPessoa, getIdPrograma(), getAnoBaseCalendario());
            Map<Pessoa, List<Pair<Date, Date>>> posDocDocente = docenteColetaDao.findDocentes(idsPessoa, getIdPrograma(), getAnoBaseCalendario());
            Map<Pessoa, List<Pair<Date, Date>>> posDocParticipante = participanteColetaDao.findParticipanteExternos(idsPessoa, getIdPrograma(), getAnoBaseCalendario());

            Map<Long, List<DiscenteSituacaoCurso>> discentesSituacoes = discenteColetaDao.findDiscenteSituacaoByPessoasPrograma(idsPessoa, getIdPrograma());
            
            InformacoesContextoEnvioColeta info = preencherInformacoesPosDoc(idsPessoa);

            for (PosDoc posDoc : listaPosDoc) {
                String sgIes = isProgramaEmRede() ? posDoc.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino() : null;
                Pendencia pendencia = criarPendencia(posDoc.getPessoa().getNmPessoa().toUpperCase(), sgIes, posDoc);

                validateDadosObrigatorios(info, posDoc, pendencia);
                verificaInicioPrograma(posDoc, pendencia);
                verificaInicioIesPrograma(posDoc, pendencia);
                verificaDiscenteDocenteParticipantePosDoc(posDocDiscente, posDocDocente, posDocParticipante, posDoc, pendencia);
                addPendencia(pendencia);
            }
        }
    }


    private InformacoesContextoEnvioColeta preencherInformacoesPosDoc(Collection<Long> idsPessoa) {
        InformacoesContextoEnvioColeta info = new InformacoesContextoEnvioColeta();
        info.setIdentificadoresPessoa(dadosColetaDao.findUltimoIdentificadorByPessoa(idsPessoa));
        info.setTitulosPessoa(dadosColetaDao.findTituloMaisRecenteByPessoa(idsPessoa,getAnoBaseCalendario()));
        info.setAbreviaturasPessoa(dadosColetaDao.findAbreviaturasByPessoa(idsPessoa));
        info.setEmailsPessoa(dadosColetaDao.findEmailsByPessoa(idsPessoa));

        return info;
    }

    private void validateDadosObrigatorios(InformacoesContextoEnvioColeta info, PosDoc posDoc, Pendencia pendencia) {
        ListaMensagens erros = new ListaMensagens();

        validateRequired(posDoc.getRelacionamentoPessoa().getPessoaFisica(), "Pessoa", erros);
        validateRequired(posDoc.getRelacionamentoPessoa().getPessoaFisica().getNmPessoa(), "Nome", erros);
        validateRequired(posDoc.getRelacionamentoPessoa().getPessoaFisica().getDtNascimento(), "Data Nascimento", erros);
        validateRequired(posDoc.getRelacionamentoPessoa().getPessoaFisica().getDescricaoTpGenero(), "Sexo", erros);
        validateRequired(posDoc.getRelacionamentoPessoa().getPessoaFisica().getPais(), "Nacionalidade", erros);

        validateRequired(info.getIdentificadoresPessoa().get(posDoc.getRelacionamentoPessoa().getPessoaFisica()), "CPF", erros);
        validateRequired(info.getEmailsPessoa().get(posDoc.getRelacionamentoPessoa().getPessoaFisica()), "E-mail", erros);
        validateRequired(info.getAbreviaturasPessoa().get(posDoc.getRelacionamentoPessoa().getPessoaFisica()), "Abreviatura", erros);

        TituloPessoaFisica tituloPessoaFisica = info.getTitulosPessoa().get(posDoc.getRelacionamentoPessoa().getPessoaFisica());

        if (ValidatorUtil.isNotEmpty(tituloPessoaFisica)) {
            validateRequired(tituloPessoaFisica,"Título", erros);
            validateRequired(tituloPessoaFisica.getGrauAcademico(), "Nível", erros);
            validateRequired(tituloPessoaFisica.getDataFimTitulo(), "Data da Titulação", erros);
            validateRequired(tituloPessoaFisica.getAreaConhecimento(), "Área de Conhecimento", erros);

            if(ValidatorUtil.validateRequired(tituloPessoaFisica.getInstituicaoEnsino(), "Instituição de Ensino", erros))
                ValidatorUtil.validateRequired(tituloPessoaFisica.getInstituicaoEnsino().getPais(), "País da Instituição de Ensino", erros);
        }

        if (!erros.isEmpty())
            pendencia.addMensagemErro("Há dados obrigatórios que não foram informados.");
    }

    private void verificaInicioPrograma(PosDoc posDoc, Pendencia pendencia) {
        Date dataInicioPrograma = parametros.getPrograma().getDataInicioFuncionamento();
        if (descartarHoras(posDoc.getVinculoAtual().getDataInicio()).before(descartarHoras(dataInicioPrograma)))
            pendencia.addMensagemErro("Para que seja possível cadastrar o Pós-Doc, é necessário que sua data de vínculo com o programa seja maior ou igual a " +
                    "data de início do programa (" + StringUtil.formataData(dataInicioPrograma, "dd/MM/yyyy") + ").");
    }
    
    private void verificaInicioIesPrograma(PosDoc posDoc, Pendencia pendencia) {
    	
    	Date dataInclusao = posDoc.getProgramaInstituicaoEnsino().getPeriodoAtual().getDataInclusao();
        if (posDoc.getVinculoAtual().getDataInicio().before(dataInclusao))
        	pendencia.addMensagemErro("Para que seja possível cadastrar o pós-doc é necessário que sua data de vínculo com o programa seja maior ou igual à data da " +
        			"associação da instituição de ensino com o programa ("+StringUtil.formataData(dataInclusao, "dd/MM/yyyy")+")");
        
    }

    private void verificaDiscenteDocenteParticipantePosDoc(Map<Pessoa, List<Pair<Date, Date>>> posDocDiscente, Map<Pessoa, List<Pair<Date, Date>>> posDocDocente, Map<Pessoa, List<Pair<Date, Date>>> posDocParticipante, PosDoc posDoc, Pendencia pendencia) {
        EnvioColetaHelper.verificaDiscenteDocenteParticipantePosDoc(posDocDiscente, TipoRelacionamentoPessoa.TIPO_DISCENCIA, posDoc.getPessoa(), TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC,
                posDoc.getVinculoAtual().getDataInicio(), posDoc.getVinculoAtual().getDataFim(), pendencia, parametros.getCalendario());

        EnvioColetaHelper.verificaDiscenteDocenteParticipantePosDoc(posDocDocente, TipoRelacionamentoPessoa.TIPO_DOCENCIA, posDoc.getPessoa(), TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC,
                posDoc.getVinculoAtual().getDataInicio(), posDoc.getVinculoAtual().getDataFim(), pendencia, parametros.getCalendario());

        EnvioColetaHelper.verificaDiscenteDocenteParticipantePosDoc(posDocParticipante, TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO, posDoc.getPessoa(), TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC,
                posDoc.getVinculoAtual().getDataInicio(), posDoc.getVinculoAtual().getDataFim(), pendencia, parametros.getCalendario());
    }

}