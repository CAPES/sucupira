package br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.discentelegado.dao.DiscenteLegadoPersistDao;
import br.gov.capes.scpb.webservice.MotivoEnum;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.integracaodiscentelegado.ServicoDiscenteLegado;
import br.gov.capes.sucupira.coletaonline.relatorios.dominio.DadosBolsaDTO;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.geradorCodigo.EEstrategiaGeracaoCodigo;
import br.gov.capes.sucupira.gestaoppg.geradorCodigo.FabricaEstrategiaGeracaoCodigo;
import br.gov.capes.sucupira.gestaoppg.geradorCodigo.IEstrategiaGeracaoCodigo;
import br.gov.capes.sucupira.gestaoppg.helper.BolsaServiceHelper;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.mensagem.MensagemNegocioSolicitacaoMudancaModalidade;

@Stateless
public class ProcessadorMudancaModalidade extends ProcessadorSolicitacao<SolicitacaoCoordenador> {
	
	@Inject
	SolicitacaoCoordenadorDao solicitacaoCoordenadorDao;
	
	@Inject
	CalendarioEventoDao calendarioEventoDao;
	
	@Inject
	CorreioEletronicoDao correioEletronicoDao;
	
	@Inject
	ProgramaDao programaDao;
	
	@Inject
	DiscenteLegadoPersistDao discenteLegadoPersistDao;
	
	@Inject
	DiscenteSituacaoCursoDao discenteSituacaoCursoDao;
	
	@Inject
	private ServicoDiscenteLegado servicoDiscenteLegado;
	
	@Inject 
	private BolsaServiceHelper bolsaService;

	@Override
	public void solicitar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException, ArqException {
		validaCadastrar(solicitacao);

		populaDadosSolicitacao(solicitacao, true);
		
		persistirDados(solicitacao);
		
		alterarStatusSolicitacao(solicitacao);
	}
	
	@Override
	public void reEnviar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException, ArqException {
		validaCadastrar(solicitacao);
		
		populaDadosSolicitacao(solicitacao, false);
		
		persistirDados(solicitacao);
		
		alterarStatusSolicitacao(solicitacao);
	}
	
	@Override
	public void autorizar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException, ArqException {
		alterarStatusHomologacao(solicitacao, StatusSolicitacao.AUTORIZADA);
	}

	@Override
	public void retornar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException, ArqException {
		alterarStatusHomologacao(solicitacao, StatusSolicitacao.RETORNADA);
	}
	
	public void retornarArea(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException, ArqException {
		alterarStatusHomologacao(solicitacao, StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO);
	}

	@Override
	public void recusar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException, ArqException {
		alterarStatusHomologacao(solicitacao, StatusSolicitacao.RECUSADA);
	}

	@Override
	public void homologar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException, ArqException, Exception {
		if ((getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR)) && !calendarioEventoDao.existeCalendarioAtivoSolicitacoes(Evento.MUDANCA_MODALIDADE))
			throw new NegocioException(MensagemNegocioSolicitacaoMudancaModalidade.MSG733.getMsg());
		
		persisteDocumentos(solicitacao);
		
		if (solicitacao.getSituacao().getStatus() == StatusSolicitacao.ENVIADA)
			alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		else if (solicitacao.getSituacao().getStatus() == StatusSolicitacao.AUTORIZADA)
			alterarStatus(solicitacao, StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO);
		else if (solicitacao.getSituacao().getStatus() == StatusSolicitacao.AGUARDANDO_HOMOLOGACAO_AREA_AVALIACAO)
			alterarStatus(solicitacao, StatusSolicitacao.HOMOLOGADO_AREA_AVALIACAO);
		else if (solicitacao.getSituacao().getStatus() == StatusSolicitacao.HOMOLOGADO_AREA_AVALIACAO) {
			if(solicitacao.getSolicitacaoAlteracaoPrograma().isMundancaModalidadeEnsino())
				mudarModalidadeEnsinoPrograma(solicitacao);

			if(ValidatorUtil.isNotEmpty(solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeDestino()))
				mudarModalidadePrograma(solicitacao);
			
			alterarStatus(solicitacao, StatusSolicitacao.HOMOLOGADA);
		}
		
		notificarUsuario(solicitacao);
	}
	
	private void alterarStatusHomologacao(SolicitacaoCoordenador solicitacao, int status) throws ArqException {
		persisteDocumentos(solicitacao);
		alterarStatus(solicitacao, status);
		notificarUsuario(solicitacao);
	}

	private void alterarStatusSolicitacao(SolicitacaoCoordenador solicitacao) throws ArqException {
		if (solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma())
			alterarStatus(solicitacao, StatusSolicitacao.ENVIADA);
		else
			alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		
		notificarUsuario(solicitacao);
	}
	
	private void populaDadosSolicitacao(SolicitacaoCoordenador solicitacao, boolean cadastrar) throws DAOException {
		if (cadastrar) {
			if(ValidatorUtil.isNotEmpty(solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeDestino())
					&& ValidatorUtil.isNotEmpty(solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeOrigem())) {
				solicitacao.setTipo(getGenericDao().findByPrimaryKey(TipoSolicitacao.class, TipoSolicitacao.MUDANCA_MODALIDADE));
			}else
				solicitacao.setTipo(getGenericDao().findByPrimaryKey(TipoSolicitacao.class, TipoSolicitacao.MUDANCA_MODALIDADE_ENSINO));
			
			solicitacao.setNumero(processadorSequencial.gerarProximoNumeroSequencial(solicitacao.getTipo()));
			solicitacao.setAno(CalendarUtil.getAnoAtual());
			solicitacao.setDataSolicitacao(new Date());
		}
		
		solicitacao.getSolicitacaoAlteracaoPrograma().setDhUltimaAlteracao(new Date());
		solicitacao.getSolicitacaoAlteracaoPrograma().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
	}
	
	private void persistirDados(SolicitacaoCoordenador solicitacao) throws DAOException, NegocioException {
		save(solicitacao);
		save(solicitacao.getSolicitacaoAlteracaoPrograma());
		
		persisteDocumentos(solicitacao);
	}

	private void persisteDocumentos(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException {
		validaDocumentosAnexos(solicitacao.getDocumentos());
		anexarDocumentos(solicitacao);
	}

	private void mudarModalidadePrograma(SolicitacaoCoordenador solicitacao) throws DAOException, NegocioException {
		// Altera modalidade do Programa
		Programa p = getGenericDao().findByPrimaryKey(solicitacao.getPrograma());
		ProgramaModalidade m = getGenericDao().findByPrimaryKey(solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeDestino());
		
		p.setModalidade(m);
		save(p);
		
		// Altera o código dos cursos
		List<Curso> cursos = getGenericDao().findByField(Curso.class, "programa.id", solicitacao.getPrograma().getId());
		
		IEstrategiaGeracaoCodigo estrategia = FabricaEstrategiaGeracaoCodigo.createEstrategiaGeracao(EEstrategiaGeracaoCodigo.ANTIGA);
		
		for (Curso c : cursos) {
			c.setModalidade(m);
			String codigoCurso = "";
			if (c.getGrauAcademico().isMestradoAcademico()) {
				codigoCurso = estrategia.gerarCodigoCurso(solicitacao.getPrograma(), new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL));
				c.setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL));
			} else if (c.getGrauAcademico().isDoutorado()) {
				codigoCurso = estrategia.gerarCodigoCurso(solicitacao.getPrograma(), new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL));
				c.setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL));
			} else if (c.getGrauAcademico().isMestradoProfissional()) {
				codigoCurso = estrategia.gerarCodigoCurso(solicitacao.getPrograma(), new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
				c.setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
			} else if (c.getGrauAcademico().isDoutoradoProfissional()) {
				codigoCurso = estrategia.gerarCodigoCurso(solicitacao.getPrograma(), new GrauAcademico(GrauAcademico.DOUTORADO));
				c.setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO));
			}
			c.setCodigo(codigoCurso);
			c.setCodigoSNPG(codigoCurso);
		}
		
		save(cursos);
		
		List<Discente> discentesPrograma = getGenericDao().findByField(Discente.class, "programa.id", solicitacao.getPrograma().getId());
		
		// Altera o grau acadêmico dos discentes
		for (Discente d : discentesPrograma) {
			if (solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeOrigem().isAcademica()) {
				if (d.getGrauAcademico().isMestradoAcademico())
					d.setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL));
				else if (d.getGrauAcademico().isDoutorado())
					d.setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL));
			} else {
				if (d.getGrauAcademico().isMestradoProfissional())
					d.setGrauAcademico(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO));
				else if (d.getGrauAcademico().isDoutoradoProfissional())
					d.setGrauAcademico(new GrauAcademico(GrauAcademico.DOUTORADO));
			}
		}
		
		save(discentesPrograma);
		
		// Altera o grau acadêmico dos discentes legado
		boolean isProgramaEmAssociacao = programaDao.isProgramaEmAssociacao(solicitacao.getPrograma().getId());
		
		if (ParametroHelper.getInstance().getParametroLong("sucupira.integracaodiscentelegado") == 1) {
			for (Discente d : discentesPrograma) {
				if (!d.getGrauAcademico().isBacharelado()) {
					atualizaUsuarioHoraUltimaAlteracao(d);
					d.setDataMatricula(discenteSituacaoCursoDao.findDataMatriculaDiscente(d.getId()));
//					DiscenteLegado discenteLegado = ParserDiscenteLegado.parse(d, isProgramaEmAssociacao);
//					discenteLegadoPersistDao.saveUpdateDiscenteLegado(discenteLegado);
				}
			}
		}
		
		
		
		cancelarBolsa(discentesPrograma);
	}
	
	private void cancelarBolsa(List<Discente> discentesPrograma) throws NegocioException, DAOException {
		List<DadosBolsaDTO> bolsas = new ArrayList<>();
		for (Discente d : discentesPrograma) {
			
			if (!d.getGrauAcademico().isGraduacao()) {
				DadosBolsaDTO dadosBolsa = new DadosBolsaDTO();
				dadosBolsa.setNomeDiscente(d.getNome());
				dadosBolsa.setIdentificadorRegistrado(d.getPessoa().getDsIdentificadorRegistrado());
				dadosBolsa.setTpIdentificadorRegistrado(d.getPessoa().getTipoIdentificador().getDsTipoIdentificador());
				dadosBolsa.setSituacaoDiscente(d.getSituacaoAtual().getDiscenteSituacao().getDenominacao());
				
				bolsas.add(dadosBolsa);
			}
		}
		
		List<DadosBolsaDTO> listaBolsas = bolsaService.recuperaDadosBolsasEmLote(bolsas, null);
		disc: for (Discente d : discentesPrograma) {
			if (!d.getGrauAcademico().isGraduacao()) {
				for (DadosBolsaDTO bolsa : listaBolsas) {
					if (d.getPessoa().getDsIdentificadorRegistrado()
							.equalsIgnoreCase(bolsa.getIdentificadorRegistrado())) {
						servicoDiscenteLegado.cancelarBolsa(d, MotivoEnum.TRANSFERIDO_MODALIDADE.toString());
						continue disc;
					}
				}
			}
		}
	}

	private void atualizaUsuarioHoraUltimaAlteracao(Discente d) {
		d.setDhUltimaAlteracao(new Date());
		d.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		d.getSituacaoAtual().setData(CloneUtil.clone(CalendarUtil.setHoraMinutos(d.getSituacaoAtual().getData())));
		d.getSituacaoAtual().setDhUltimaAlteracao(new Date());
		d.getSituacaoAtual().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
	}

	@Override
	protected void notificarUsuario(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException, ArqException {
		String conteudo = "Caro " + solicitacao.getRelacionamento().getSubPapel().getTipoPapel().getDescricao() + ",<br><br>" +
			"A situação da solicitação de mudança de modalidade de programa, com os seguintes dados:<br><br>" +
			"Nº/Ano da Solicitação: <b>" + solicitacao.getNumeroAno() + "</b><br>" +
			"Instituição de Ensino: <b>" + solicitacao.getIes().getNmPessoa() + "</b><br>" +
			"Programa: <b>" + solicitacao.getPrograma().getDescricao() + "</b><br>" +
			"Data da Solicitação: <b>" + StringUtil.formataData(solicitacao.getDataSolicitacao()) + "</b><br>" +
			"Justificativa: <b>" + solicitacao.getDescricao() + "</b><br><br>" +
			"foi alterada no dia <b>" + StringUtil.formataData(new Date()) + "</b>, e " +
			"apresenta a situação atual de <b>" + solicitacao.getStatus().getDescricao() + "</b>.";
		
		CorreioEletronico ce = correioEletronicoDao.findCorreioEletronicoByPessoa(solicitacao.getRelacionamento().getSubPapel().getPessoa().getId());
		String contato = ce.getDsCorreioEletronico();
		
		enviarEmail(contato,"Solicitação de Mudança de Modalidade de Programa", conteudo);
	}
	
	private void validaCadastrar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException {
		if (solicitacao == null)
			throw new NegocioException("Dados da solicitação de mudança de modalidade não informados.");
		
		if (ValidatorUtil.isEmpty(solicitacao.getPrograma()))
			throw new NegocioException(MensagemNegocioSolicitacaoMudancaModalidade.MSG595.getMsg());
		
		if (solicitacao.getPrograma().getSituacaoPrograma().getTipoSituacao().isEmProjeto())
			throw new NegocioException("Não é possível solicitar mudança de modalidade, pois o programa está em projeto.");
		
		if (solicitacao.getPrograma().getSituacaoPrograma().getTipoSituacao().isEmDesativacao())
			throw new NegocioException("Não é possível solicitar mudança de modalidade, pois o programa está em processo de desativação.");
		
		if (solicitacao.getPrograma().getSituacaoPrograma().getTipoSituacao().isDesativado())
			throw new NegocioException("Não é possível solicitar mudança de modalidade, pois o programa foi desativado.");
		
		if (!calendarioEventoDao.existeCalendarioAtivoSolicitacoes(Evento.MUDANCA_MODALIDADE))
			throw new NegocioException(MensagemNegocioSolicitacaoMudancaModalidade.MSG733.getMsg());
		
		if (ValidatorUtil.isEmpty(solicitacao))
			if (solicitacaoCoordenadorDao.existeSolicitacaoMudancaModalidadePendente(solicitacao.getSolicitacaoAlteracaoPrograma().getPrograma().getId()))
				throw new NegocioException(MensagemNegocioSolicitacaoMudancaModalidade.MSG732.getMsg());
		
		if (ValidatorUtil.isEmpty(solicitacao.getDescricao()))
			throw new NegocioException("Dados obrigatórios da solicitação de mudança de modalidade não foram informados.");
		
		if (solicitacao.getDescricao().length() > 4000)
			throw new NegocioException("O campo justificativa pode ter no máximo 4000 caracteres.");
		
		if (ValidatorUtil.isEmpty(solicitacao.getDocumentos()))
			throw new NegocioException(MensagemNegocioSolicitacaoMudancaModalidade.MSG597.getMsg());
		
		validaDocumentosAnexos(solicitacao.getDocumentos());
	}

	private void validaDocumentosAnexos(List<SolicitacaoDocumento> documentos) throws NegocioException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		for (SolicitacaoDocumento d : documentos) {
			if (d.getArquivo().getTamanho() > SolicitacaoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE)
				erros.addErro(MensagemNegocioSolicitacaoMudancaModalidade.MSG569.getMsg());
			
			if (!SolicitacaoDocumento.EXTENSOES_COMPATIVEIS.contains(d.getArquivo().getExtensao()))
				erros.addErro(MensagemNegocioSolicitacaoMudancaModalidade.MSG411.getMsg());
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	private void mudarModalidadeEnsinoPrograma(SolicitacaoCoordenador solicitacao) throws DAOException, NegocioException {
		// Altera modalidade de Ensino do Programa
		Programa p = getGenericDao().findByPrimaryKey(solicitacao.getPrograma());
		
		p.setModalidadeEnsino(solicitacao.getSolicitacaoAlteracaoPrograma().getModalidadeEnsinoDestino());
		
		save(p);
	}

}