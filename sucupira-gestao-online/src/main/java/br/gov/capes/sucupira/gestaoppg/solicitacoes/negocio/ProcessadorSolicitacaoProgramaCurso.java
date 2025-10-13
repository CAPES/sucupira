package br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio;

import java.sql.SQLSyntaxErrorException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.email.MailHelper;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCadastroAlteracao;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoCampoSolicitacao.CamposCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoCampoSolicitacao.CamposPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoEntidadeSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;

/**
 * Responsável por realizar as validações das regras de negócio de alteração de programa/curso
 *
 * @author Igor Linnik
 *
 */
@Stateless
public class ProcessadorSolicitacaoProgramaCurso extends ProcessadorSolicitacao<SolicitacaoCoordenador>{

    /** Responsável pelas consultas de referentes ao histórico de solicitações */
    @Inject
    private HistoricoSolicitacaoDao historicoDao;

    /** Responsável pelas consultas de coordenador */
    @Inject
    private PessoaDao pessoaDao;

    /**
     * Responsável por realizar a solicitação de Alteração do Programa/Curso
     *
     * @param solicitacao
     * @param isCoordenador 
     * @throws DAOException
     * @throws NegocioException
     * @throws SQLSyntaxErrorException
     */
    public void solicitar(SolicitacaoCoordenador solicitacao) throws DAOException, NegocioException{
        validate(solicitacao);

        solicitacao.setTipo(getGenericDao().findByPrimaryKey(solicitacao.getTipo()));
        solicitacao.setNumero(processadorSequencial.gerarProximoNumeroSequencial(solicitacao.getTipo()));
        solicitacao.setAno(CalendarUtil.getAnoAtual());
        solicitacao.setDataSolicitacao(new Date());
        solicitacao.setObservacao(solicitacao.getDescricao());

        dao.save(solicitacao);
        anexarDocumentos(solicitacao);

        if(solicitacao.getPrograma().isSelecionado()) {
            SolicitacaoCadastroAlteracao sca = new SolicitacaoCadastroAlteracao();
            sca.setConteudoDestino(solicitacao.getPrograma().getNovoNome());
            sca.setConteudoOrigem(solicitacao.getPrograma().getNome());
            sca.setCodigoCampo(CamposPrograma.CAMPO_NOME_PROGRAMA);
            sca.setCodigoTipoEntidade(TipoEntidadeSolicitacao.PROGRAMA);
            sca.setIdEntidade(solicitacao.getPrograma().getId());
            sca.setSolicitacao(solicitacao);
            sca.setAprovado(null);
            dao.save(sca);
        }

        for(Curso c : solicitacao.getPrograma().getCursos()){
            if(c.isSelecionado()) {
                SolicitacaoCadastroAlteracao sca = new SolicitacaoCadastroAlteracao();
                sca.setConteudoDestino(c.getNovoNome());
                sca.setConteudoOrigem(c.getNome());
                sca.setCodigoCampo(CamposCurso.CAMPO_NOME_CURSO);
                sca.setCodigoTipoEntidade(TipoEntidadeSolicitacao.CURSO);
                sca.setIdEntidade(c.getId());
                sca.setSolicitacao(solicitacao);
                sca.setAprovado(null);
                dao.save(sca);
            }
        }

        if(solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
            alterarStatus(solicitacao, StatusSolicitacao.ENVIADA);
        } else {
            alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
        }
        enviarEmailDeCadastroDeSolicitacao(solicitacao);
    }

    private void enviarEmailDeCadastroDeSolicitacao(SolicitacaoCoordenador solicitacao) throws DAOException {
    	String assunto = "Solicitação de " + solicitacao.getTipo().getDescricao();

    	String destinatario = getDao(CorreioEletronicoDao.class)
    			.findCorreioEletronicoByPessoa(solicitacao.getRelacionamento().getSubPapel().getPessoa().getId())
    			.getDsCorreioEletronico();
    	
    	StringBuilder conteudo = montarCorpoPadraoDeEmailDeSolicitacao(solicitacao);
    	
    	if (solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
    		conteudo.append("foi enviada para o(a) pró-reitor(a) da instituição, no dia <b>" + new SimpleDateFormat("dd/MM/yyyy").format(new Date()) + "</b>, ")
    			.append("e está na situação <b>A HOMOLOGAR PELO PRÓ-REITOR</b>.");
    	} else {
    		conteudo.append("foi enviada para a CAPES, no dia <b>" + new SimpleDateFormat("dd/MM/yyyy").format(new Date()) + "</b>, ")
			.append("e está na situação <b>AGUARDANDO HOMOLOGAÇÃO DA CAPES</b>.");
    	}
    	
    	
    	serviceEmail.send(MailHelper.criarEmail(assunto, conteudo.toString(), destinatario));
	}
    
    private void enviarEmailDeRespostaDeSolicitacao(SolicitacaoCoordenador solicitacao, int status, boolean isRespostaDoProReitor, boolean isRespostaDoCoordenadorDeArea) throws DAOException {
    	String assunto = "Solicitação de " + solicitacao.getTipo().getDescricao();

    	String destinatario = getDao(CorreioEletronicoDao.class)
    			.findCorreioEletronicoByPessoa(solicitacao.getRelacionamento().getSubPapel().getPessoa().getId())
    			.getDsCorreioEletronico();
    	
    	StringBuilder conteudo = montarCorpoPadraoDeEmailDeSolicitacao(solicitacao);
    	
    	if (isRespostaDoProReitor) {
    		conteudo.append("foi analisada pelo(a) pró-reitor(a) da instituição, no dia <b>" + new SimpleDateFormat("dd/MM/yyyy").format(new Date()) + "</b>, ")
				.append("e está na situação <b>" + StatusSolicitacao.getDescricao(status)  + "</b>.");
    	} else if (isRespostaDoCoordenadorDeArea) {
    		conteudo.append("foi analisada pelo Coordenador de Área de Avaliação, no dia <b>" + new SimpleDateFormat("dd/MM/yyyy").format(new Date()) + "</b>, ")
			.append("e está na situação <b>" + StatusSolicitacao.getDescricao(status)  + "</b>.");
    	} else {
    		conteudo.append("foi analisada pela CAPES, no dia <b>" + new SimpleDateFormat("dd/MM/yyyy").format(new Date()) + "</b>, ")
				.append("e está na situação <b>" + StatusSolicitacao.getDescricao(status)  + "</b>.");
    	}
		
    	serviceEmail.send(MailHelper.criarEmail(assunto, conteudo.toString(), destinatario));
	}

	private StringBuilder montarCorpoPadraoDeEmailDeSolicitacao(SolicitacaoCoordenador solicitacao) {
		String identificacao = solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma() ? "Coordenador(a) de Programa" : "Pró-Reitor(a)";
    	
    	StringBuilder conteudo = new StringBuilder("<b>Prezado(a) " + identificacao + ",</b>")
    			.append("<br/><br/>")
    			.append("Sua solicitação de mudança de nome de programa/curso, com os seguintes dados:")
    			.append("<br/><br/>")
    			.append("<b>Número/Ano:</b> " + solicitacao.getNumeroAno() + "<br/>")
    			.append("<b>Instituição de Ensino:</b> " + solicitacao.getIes().getNmPessoa() + "<br/>")
    			.append("<b>Programa:</b> " + solicitacao.getPrograma().getNome() + "(" + solicitacao.getPrograma().getCodigo() + ")")
    			.append("<br/><br/>");
    	
    	if(ValidatorUtil.isNotEmpty(solicitacao.getPrograma().getNovoNome())) {
    		conteudo
	    		.append("<b>Mudança de Nome do Programa</b><br/>")
				.append("<b>Nome Anterior do Programa:</b> " + solicitacao.getPrograma().getNome() + "<br/>")
				.append("<b>Novo Nome do Programa:</b> " + solicitacao.getPrograma().getNovoNome())
				.append("<br/><br/>");
    	}
    	
    	boolean tituloAreaColocado = false;
    	for(Curso c : solicitacao.getPrograma().getCursos()){
            if(c.isSelecionado()) {
            	if (!tituloAreaColocado) {
            		conteudo.append("<b>Mudança(s) do(s) nome(s) dos curso(s)</b><br/>");
            		tituloAreaColocado = true;
            	}
            	conteudo
            		.append("<b>Nível:</b> " + c.getGrauAcademico().getDenominacao() + "<br/>")
            		.append("<b>Nome Anterior do Cursos:</b> " + c.getNome() + "<br/>")
            		.append("<b>Novo Nome do Cursos:</b> " + c.getNovoNome())
            		.append("<br/><br/>");
            }
        }
		return conteudo;
	}

	/**
     * Responsável por reenviar a solicitação de Alteração do Programa/Curso
     *
     * @param solicitacao
     * @throws DAOException
     * @throws NegocioException
     */
    public void reEnviar(SolicitacaoCoordenador solicitacao) throws DAOException, NegocioException{
        String justificativa = solicitacao.getDescricao();
        String usuario = solicitacao.getUsuarioUltimaAlteracao();

        solicitacao.setObservacao(solicitacao.getDescricao());


        if(solicitacao.getPrograma().isSelecionado()) {
            if( ! solicitacao.isContemAlteracaoPrograma()) {
                SolicitacaoCadastroAlteracao sca = new SolicitacaoCadastroAlteracao();
                sca.setConteudoDestino(solicitacao.getPrograma().getNovoNome());
                sca.setConteudoOrigem(solicitacao.getPrograma().getNome());
                sca.setCodigoCampo(CamposPrograma.CAMPO_NOME_PROGRAMA);
                sca.setCodigoTipoEntidade(TipoEntidadeSolicitacao.PROGRAMA);
                sca.setIdEntidade(solicitacao.getPrograma().getId());
                sca.setSolicitacao(solicitacao);
                dao.save(sca);
            } else {
                SolicitacaoCadastroAlteracao sca = solicitacao.getAlteracaoPrograma();
                dao.updateField(SolicitacaoCadastroAlteracao.class, sca.getId(), "conteudoDestino", solicitacao.getPrograma().getNovoNome() );
            }
        } else {
            if(solicitacao.isContemAlteracaoPrograma()) {
                SolicitacaoCadastroAlteracao sca = solicitacao.getAlteracaoPrograma();
                remove(sca);
            }
        }

        for(Curso curso : solicitacao.getPrograma().getCursos()){
            if(curso.isSelecionado()) {

                //se existir registro de alteracao, atualizar
                //se nao exitir registro de alteração, criar

                boolean existeRegistroAlteracao = false;

                if(ValidatorUtil.isNotEmpty(solicitacao.getAlteracoesCurso())) {
                    for(SolicitacaoCadastroAlteracao solAltCurso : solicitacao.getAlteracoesCurso()){
                        if(curso.getId() == solAltCurso.getCurso().getId()){
                            solAltCurso.setConteudoDestino(curso.getNovoNome());
                            dao.updateField(SolicitacaoCadastroAlteracao.class,solAltCurso.getId(),"conteudoDestino",solAltCurso.getConteudoDestino());
                            existeRegistroAlteracao = true;
                        }
                    }
                }

                if( ! existeRegistroAlteracao) {
                    SolicitacaoCadastroAlteracao sca = new SolicitacaoCadastroAlteracao();
                    sca.setConteudoDestino(curso.getNovoNome());
                    sca.setConteudoOrigem(curso.getNome());
                    sca.setCodigoCampo(CamposCurso.CAMPO_NOME_CURSO);
                    sca.setCodigoTipoEntidade(TipoEntidadeSolicitacao.CURSO);
                    sca.setIdEntidade(curso.getId());
                    sca.setSolicitacao(solicitacao);
                    dao.save(sca);
                }

            } else {
                //se existir registro de alteracao, remover
                if(ValidatorUtil.isNotEmpty(solicitacao.getAlteracoesCurso())) {
                    for(SolicitacaoCadastroAlteracao solAltCurso : solicitacao.getAlteracoesCurso()){
                        if(curso.getId() == solAltCurso.getCurso().getId()){
                            remove(solAltCurso);
                        }
                    }
                }
            }
        }

        solicitacao.setDescricao(justificativa);
        solicitacao.setUsuarioUltimaAlteracao(usuario);

        if(solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma())
            alterarStatus(solicitacao, StatusSolicitacao.ENVIADA);
        else
            alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);

        dao.update(solicitacao);
        anexarDocumentos(solicitacao);
        enviarEmailDeCadastroDeSolicitacao(solicitacao);
    }

    /**
     * Responsável por autorizar a solicitação de alteração do curso/programa
     *
     * @param solicitacao
     * @throws DAOException
     */
    public void autorizar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
    	StatusSolicitacao statusAnterior = solicitacao.getStatus();
        alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
        enviarEmailDeRespostaDeSolicitacao(solicitacao, StatusSolicitacao.AUTORIZADA, statusAnterior.isEnviado(), false);
    }

    /**
     * Responsável por retornar a solicitação de alteração do curso/programa
     *
     * @param solicitacao
     * @throws DAOException
     */
    public void retornar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
        StatusSolicitacao statusAnterior = solicitacao.getStatus();
        alterarStatus(solicitacao, StatusSolicitacao.RETORNADA);
       	enviarEmailDeRespostaDeSolicitacao(solicitacao, StatusSolicitacao.RETORNADA, statusAnterior.isEnviado(), statusAnterior.isPendenteAvaliacaoCoordAreaAvaliacaoProg());
    }


    /**
     * Responsável por retornar a solicitação de alteração do curso/programa para o
     * coordenador de área de avaliação
     *
     * @param solicitacao
     * @throws DAOException
     */
    public void retornarParaCoordenadorAreaAvaliacao(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
        alterarStatus(solicitacao, StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO);
        enviarEmailDeRespostaDeSolicitacao(solicitacao, StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO, false, false);
    }

    /**
     * Responsável por recusar a solicitação de alteração do curso/programa
     *
     * @param solicitacao
     * @throws DAOException
     */
    public void recusar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
    	StatusSolicitacao statusAnterior = solicitacao.getStatus();
        alterarStatus(solicitacao, StatusSolicitacao.RECUSADA);
       	enviarEmailDeRespostaDeSolicitacao(solicitacao, StatusSolicitacao.RECUSADA, statusAnterior.isEnviado(), statusAnterior.isPendenteAvaliacaoCoordAreaAvaliacaoProg());
    }

    /**
     * Responsável por enviar a solicitação para análise do coordenador de área de avaliação
     *
     * @param solicitacao
     * @throws DAOException
     */
    public void enviarParaAnaliseCoordenadorAreaAvaliacaoPrograma(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
        alterarStatus(solicitacao, StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO);
       	enviarEmailDeRespostaDeSolicitacao(solicitacao, StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO, false, false);
    }

    /**
     * Responsável por enviar a solicitação para análise do coordenador de área de avaliação
     *
     * @param solicitacao
     * @throws DAOException
     */
    public void enviarParaCapesHomologarMudancaNome(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException {
        alterarStatus(solicitacao, StatusSolicitacao.HOMOLOGADO_AREA_AVALIACAO);

        for(SolicitacaoCadastroAlteracao sca : solicitacao.getSolicitacaoCadastroAlteracoes()) {
            getGenericDao().updateField(SolicitacaoCadastroAlteracao.class,sca.getId(),"aprovado",sca.getAprovado());
        }

        enviarEmailDeRespostaDeSolicitacao(solicitacao, StatusSolicitacao.HOMOLOGADO_AREA_AVALIACAO, false, true);
    }

    /**
     * Responsável realizar a homologação de alteração do curso/programa
     *
     * @return
     * @throws Exception
     */
    public void homologar(SolicitacaoCoordenador solicitacao) throws Exception{

        if(solicitacao.isContemAlteracaoPrograma() && solicitacao.getAlteracaoPrograma().getAprovado()){
            Programa programa = getGenericDao().findByPrimaryKey(solicitacao.getPrograma());
            programa.setNome(solicitacao.getAlteracaoPrograma().getConteudoDestino());
            update(programa);
        }

        if(solicitacao.isContemAlteracaoCurso()) {
            for(SolicitacaoCadastroAlteracao sca : solicitacao.getAlteracoesCurso()) {
                if(sca.getAprovado()) {
                    Curso c = getGenericDao().findByPrimaryKey(sca.getCurso());
                    c.setNome(sca.getConteudoDestino());
                    update(c);
                }
            }
        }

        anexarDocumentos(solicitacao);

        StatusSolicitacao statusAnterior = solicitacao.getStatus();
        alterarStatus(solicitacao, StatusSolicitacao.HOMOLOGADA);
       	enviarEmailDeRespostaDeSolicitacao(solicitacao, StatusSolicitacao.HOMOLOGADA, statusAnterior.isEnviado(), false);
    }



    /**
     * Responsável por validar as regras de negócio referentes a alteração de programa programa/curso
     *
     * @param solicitacao
     * @throws NegocioException
     * @throws DAOException
     */
    private void validate(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{

        List<Long> idsCurso = new ArrayList<Long>();

        for(Curso c : solicitacao.getPrograma().getCursos()){
            idsCurso.add(c.getId());
            if (c.isSelecionado() && c.getSituacaoCurso().getTipoSituacao().getId() == TipoSituacao.EM_DESATIVACAO) {
                throw new NegocioException("Não é possível fazer solicitação de alteração de nome para este programa, " +
                        ", pois o curso "+c.getDescricao() +" está em processo de desativação.");
            }
        }

        if(!historicoDao.isPermiteNovaSolicitarNovoNome(solicitacao.getPrograma().getId(),idsCurso)){
            throw new NegocioException("Não é possível fazer solicitação de alteração de nome para este programa, " +
                    "pois o mesmo ainda possui uma solicitação de alteração de nome pendente.");
        }


    }

    /**
     * Responsável por enviar um email de notificação ao Coordenador de Programa
     *
     * @param solicitacao
     * @throws DAOException
     */
    protected void notificarUsuario(SolicitacaoCoordenador solicitacao) throws DAOException{
        String conteudo =
                "Caro solicitante,<br><br>" +
                        "Sua solicitação de "+ solicitacao.getTipo().getDescricao().toLowerCase() +
                        ", com os seguintes dados:<br><br>" +
                        "Instituição de Ensino: <b>" + solicitacao.getIes().getNmPessoa() + "</b><br>" +
                        "Programa: <b>" + solicitacao.getPrograma().getDescricao() + "</b><br>" +
                        "Cursos: <b>" + solicitacao.getDescricaoCursos() + "</b><br>" +
                        "Data da Solicitação: <b>" + StringUtil.formataData(solicitacao.getDataSolicitacao()) + "</b><br>" +
                        "Justificativa: <b>" + solicitacao.getDescricao() + "</b><br><br>" +
                        "foi analisada por <b>" + pessoaDao.findNomeByIdentificador(solicitacao.getUsuarioUltimaAlteracao()) +
                        "</b>, no dia <b>" + StringUtil.formataData(new Date()) + "</b>, na qual " +
                        "apresenta a situação atual de <b>" + solicitacao.getStatus().getDescricao() + "</b>.";

        MailBody mailBody = new MailBody();

        CorreioEletronico ce = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(solicitacao.getRelacionamento().getSubPapel().getPessoa().getId());
        String contato = ce.getDsCorreioEletronico();

        mailBody.setEmail(contato);
        mailBody.setAssunto("Solicitação de " + solicitacao.getTipo().getDescricao());
        mailBody.setMensagem(conteudo);
        serviceEmail.send(mailBody);
    }
    
}
