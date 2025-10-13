package br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaAreaConhecimentoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaAreaConhecimento;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;

/**
 * Responsável por realizar as validações das regras de negócio de mudança de área de um programa
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorMudancaArea extends ProcessadorSolicitacao<SolicitacaoCoordenador>{
	
	/** Responsável pelas consultas referentes ao coordenador */
	@Inject
	private PessoaDao pessoaDao;

	/** Responsável pelas consultas referentes ao correio eletrônico */
	@Inject 
	private CorreioEletronicoDao correioEletronicoDao;
	
	@Inject
	SolicitacaoCoordenadorDao solicitacaoCoordenadorDao;
	
	@Inject
	CalendarioEventoDao calendarioEventoDao;

	@Inject
	RelacionamentoPessoaDao relacionamentoDao;
	
	/**
	 * Responsável por solicitar a mudança de área de um programa pelo coordenador
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void solicitar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException,ArqException{
		validaCadastrar(solicitacao);
		
		solicitacao.setTipo(new TipoSolicitacao(TipoSolicitacao.MUDANCA_AREA_BASICA));
				
		solicitacao.setNumero(processadorSequencial.gerarProximoNumeroSequencial(solicitacao.getTipo()));
		solicitacao.setAno(CalendarUtil.getAnoAtual());
		
		solicitacao.setDataSolicitacao(new Date());
		solicitacao.setObservacao(solicitacao.getDescricao());
		
		solicitacao.getSolicitacaoAlteracaoPrograma().setDhUltimaAlteracao(new Date());
		solicitacao.getSolicitacaoAlteracaoPrograma().setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		dao.save(solicitacao);
		dao.save(solicitacao.getSolicitacaoAlteracaoPrograma());
		persisteDocumentos(solicitacao);

		RelacionamentoPessoa solicitante = relacionamentoDao.findByPrimaryKey(solicitacao.getRelacionamento());
		
		if(solicitante.getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			alterarStatus(solicitacao, StatusSolicitacao.ENVIADA);
		} else {
			alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		}
		
	}
	
	/**
	 * Responsável por reenviar uma solicitação de mudança de área através do coordenador de programa
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void reEnviar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException,ArqException{
		String justificativa = solicitacao.getDescricao();
		SolicitacaoAlteracaoPrograma solicitacaoAlteracaoPrograma = solicitacao.getSolicitacaoAlteracaoPrograma();
		String usuario = solicitacao.getUsuarioUltimaAlteracao();
		
		solicitacao.setObservacao(solicitacao.getDescricao());
		solicitacao.setDescricao(justificativa);
		solicitacao.setUsuarioUltimaAlteracao(usuario);
		solicitacao.setSolicitacaoAlteracaoPrograma(solicitacaoAlteracaoPrograma);
		
		if(solicitacao.getRelacionamento().getSubPapel().getTipoPapel().isCoordenadorPrograma()) {
			alterarStatus(solicitacao, StatusSolicitacao.ENVIADA);
		} else {
			alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		}
		
		dao.update(solicitacao);
		persisteDocumentos(solicitacao);
	}
	
	/**
	 * Responsável por homologar a solicitação de mudança de área básica do programa
	 * 
	 * @param solicitacao
	 * @throws DAOException
	 */
	public void homologar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
		validaCadastrar(solicitacao);
		
		persisteDocumentos(solicitacao);
		
		if(solicitacao.getSituacao().getStatus() == StatusSolicitacao.ENVIADA)
			alterarStatus(solicitacao, StatusSolicitacao.AUTORIZADA);
		else if(solicitacao.getSituacao().getStatus() == StatusSolicitacao.AUTORIZADA)
			alterarStatus(solicitacao, StatusSolicitacao.HOMOLOGAR_COORD_AREA_ORIGEM);			
		else if(solicitacao.getSituacao().getStatus() == StatusSolicitacao.HOMOLOGAR_COORD_AREA_ORIGEM || solicitacao.getSituacao().getStatus() == StatusSolicitacao.RETORNADA_COORD_AREA_ORIGEM)
			alterarStatus(solicitacao, StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO);
		else if(solicitacao.getSituacao().getStatus() == StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO || solicitacao.getSituacao().getStatus() == StatusSolicitacao.RETORNADA_COORD_AREA_DESTINO)
			alterarStatus(solicitacao, StatusSolicitacao.A_PUBLICAR);
		else if(solicitacao.getSituacao().getStatus() == StatusSolicitacao.A_PUBLICAR){
			homologando(solicitacao);
			alterarStatus(solicitacao, StatusSolicitacao.PUBLICADA);
		}
		
		notificarUsuario(solicitacao);
		
		if(ValidatorUtil.isEmpty(solicitacao.getSituacao().getStatus()) && 
			(solicitacao.getSituacao().getStatus() == StatusSolicitacao.HOMOLOGAR_COORD_AREA_ORIGEM || solicitacao.getSituacao().getStatus() == StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO)) {
			notificarCoordenadorArea(solicitacao);
		}
		
	}
	
	/**
	 * Responsável por executar as regras de negócio de homologação de mudança de área
	 *  
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException
	 */
	private void homologando(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
		Programa programa = getGenericDao().findByPrimaryKey(solicitacao.getPrograma());
		
		AreaConhecimento area = getGenericDao().findByPrimaryKey(
			solicitacao.getSolicitacaoAlteracaoPrograma().getNovaAreaConhecimento());
		
		/** Gerando histórico de area de conhecimento*/
		gerarHistoricoAreaConhecimento(programa,area);

		programa.setAreaConhecimento(area);
		
		getGenericDao().save(programa);
	}
	
	private void persisteDocumentos(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException {
		validarDocumentosAnexos(solicitacao.getDocumentos());
		anexarDocumentos(solicitacao);
	}
	
	private void validarDocumentosAnexos(List<SolicitacaoDocumento> documentos) throws NegocioException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		for (SolicitacaoDocumento d : documentos) {
			if (d.getArquivo().getTamanho() > SolicitacaoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE)
				erros.addErro(String.format("Não é possível enviar um arquivo cujo tamanho seja superior a %s MB.", ArquivoUtil.byteToMbyte(SolicitacaoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE)));
			
			if (!SolicitacaoDocumento.EXTENSOES_COMPATIVEIS.contains(d.getArquivo().getExtensao()))
				erros.addErro(String.format("Não é possível anexar este documento. Extensão inválida. Extensões válidas: %s.", StringUtil.geraStringUnicaSeparadaPorVirgula(SolicitacaoDocumento.EXTENSOES_COMPATIVEIS)));
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	private void alterarStatusHomologacao(SolicitacaoCoordenador solicitacao, int status) throws ArqException {
		persisteDocumentos(solicitacao);
		alterarStatus(solicitacao, status);
		notificarUsuario(solicitacao);
	}
	
	/**
	 * Responsárvel por gerar o histórico da area de conhecimento do programa
	 * 
	 * @param programa
	 * @throws DAOException 
	 */
	private void gerarHistoricoAreaConhecimento(Programa programa,AreaConhecimento areaNova) throws DAOException {

		ProgramaAreaConhecimento fromBanco = getDao(ProgramaAreaConhecimentoDao.class).findProgAreaConhecAtivoByPrograma(programa.getId());
		
		boolean insert = (fromBanco == null || fromBanco.getAreaConhecimento().getId() != areaNova.getId());
		
		if(insert && fromBanco != null){
			fromBanco.setDataFim(new Date());
			update(fromBanco);
		}
		
		if(insert){
			
			/** Verifico se já existe um registro para ser aproveitado  */
			ProgramaAreaConhecimento fromBanco2 = getDao(ProgramaAreaConhecimentoDao.class).findProgAreaConhecByProgramaArea(programa.getId(), areaNova.getId());
			if(fromBanco2 != null){
				fromBanco2.setDataInicio(new Date());
				fromBanco2.setDataFim(null);
				update(fromBanco2);
				
			}else {
				ProgramaAreaConhecimento pac = new ProgramaAreaConhecimento();
				pac.setPrograma(programa);
				pac.setAreaConhecimento(areaNova);
				pac.setDataInicio(new Date());
				pac.setDataFim(null);
				save(pac);
			}
		}
	}
	
	/**
	 * Responsável por autorizar uma solicitação de mudança de área
	 * 
	 * @param solicitacao
	 * @throws ArqException 
	 */
	public void autorizar(SolicitacaoCoordenador solicitacao) throws ArqException{
		alterarStatusHomologacao(solicitacao, StatusSolicitacao.AUTORIZADA);
	}
	
	/**
	 * Responsável por retornar a solicitação de mudança de área
	 * 
	 * @param solicitacao
	 * @throws ArqException 
	 */
	public void retornar(SolicitacaoCoordenador solicitacao) throws ArqException{
		alterarStatusHomologacao(solicitacao, StatusSolicitacao.RETORNADA);
	}
	
	/**
	 * Responsável por retornar a solicitação de mudança de área
	 * @param solicitacao
	 * @param status
	 * @throws ArqException 
	 */
	public void retornarCoordArea(SolicitacaoCoordenador solicitacao, int status) throws ArqException{
		alterarStatusHomologacao(solicitacao, status);
	}
	
	/**
	 * Responsável por recusar a solicitação de mudança de área
	 * 
	 * @param solicitacao
	 * @throws ArqException 
	 */
	public void recusar(SolicitacaoCoordenador solicitacao) throws ArqException{
		alterarStatusHomologacao(solicitacao, StatusSolicitacao.RECUSADA);
	}
	
	/**
	 * Responsável por validar as regras de negócio que envolve a mudança de área de um programa
	 * 
	 * @param solicitacao
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	public void validaCadastrar(SolicitacaoCoordenador solicitacao) throws NegocioException, DAOException{
		if (solicitacao == null)
			throw new NegocioException("Dados da solicitação de mudança de área básica não informados.");
		
		if (ValidatorUtil.isEmpty(solicitacao.getRelacionamento()))
			throw new NegocioException("Os dados do solicitante não foram informados.");
		
		if (ValidatorUtil.isEmpty(solicitacao.getPrograma()))
			throw new NegocioException("É necessário selecionar um programa.");
		
		if (solicitacao.getPrograma().getSituacaoPrograma().getTipoSituacao().isEmProjeto())
			throw new NegocioException("Não é possível solicitar mudança de área básica, pois o programa está em projeto.");
		
		if (solicitacao.getPrograma().getSituacaoPrograma().getTipoSituacao().isEmDesativacao())
			throw new NegocioException("Não é possível solicitar mudança de área básica, pois o programa está em processo de desativação.");
		
		if (solicitacao.getPrograma().getSituacaoPrograma().getTipoSituacao().isDesativado())
			throw new NegocioException("Não é possível solicitar mudança de área básica, pois o programa foi desativado.");
		
		if ((getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR)) && !calendarioEventoDao.existeCalendarioAtivoSolicitacoes(Evento.MUDANCA_AREA_BASICA))
			throw new NegocioException("Não existe calendário ativo para solicitação de mudança de área básica.");
		
		if (ValidatorUtil.isEmpty(solicitacao))
			if (solicitacaoCoordenadorDao.existeSolicitacaoMudancaAreaPendente(solicitacao.getSolicitacaoAlteracaoPrograma().getPrograma().getId()))
				throw new NegocioException("Não é possível fazer solicitação de mudança de área básica para este programa, pois, o mesmo já possui uma solicitação pendente.");
		
		if (ValidatorUtil.isEmpty(solicitacao.getDescricao()) || ValidatorUtil.isEmpty(solicitacao.getTipoOrigemSolicitacao()))
			throw new NegocioException("Dados obrigatórios da solicitação de mudança de área básica não foram informados.");
		
		if (solicitacao.getDescricao().length() > 4000)
			throw new NegocioException("O campo justificativa pode ter no máximo 4000 caracteres.");
		
		validaDocumentosAnexos(solicitacao.getDocumentos());
	}
	
	private void validaDocumentosAnexos(List<SolicitacaoDocumento> documentos) throws NegocioException {
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		
		for (SolicitacaoDocumento d : documentos) {
			if (d.getArquivo().getTamanho() > SolicitacaoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE)
				erros.addErro(String.format("Não é possível enviar um arquivo cujo tamanho seja superior a %s MB.", 
								ArquivoUtil.byteToMbyte(SolicitacaoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE)));
			
			if (!SolicitacaoDocumento.EXTENSOES_COMPATIVEIS.contains(d.getArquivo().getExtensao()))
				erros.addErro(String.format("Não é possível anexar este documento. Extensão inválida. Extensões válidas: %s.", 
								StringUtil.geraStringUnicaSeparadaPorVirgula(SolicitacaoDocumento.EXTENSOES_COMPATIVEIS)));
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	/**
	 * Responsável por enviar um email de notificação ao coordenador de programa
	 * 
	 * @param solicitacao
	 * @throws DAOException 
	 */
	protected void notificarUsuario(SolicitacaoCoordenador solicitacao) throws DAOException{
		String conteudo = 
			"Caro solicitante,<br><br>" +
			"Sua solicitação de mudança de área básica, com os seguintes dados:<br><br>" +
			"Instituição de Ensino: <b>" + solicitacao.getRelacionamento().getSuperPapel().getPessoa().getNmPessoa() + "</b><br>" +
			"Programa: <b>" + solicitacao.getPrograma().getDescricao() + "</b><br>" +
			"Área Básica: <b>" + solicitacao.getSolicitacaoAlteracaoPrograma().getAreaAntiga().getCodigoNome() + "</b><br>" +
			"Nova Área Básica: <b>" + solicitacao.getSolicitacaoAlteracaoPrograma().getNovaAreaConhecimento().getCodigoNome() + "</b><br>" +
			"Data da Solicitação: <b>" + StringUtil.formataData(solicitacao.getDataSolicitacao()) + "</b><br>" +
			"Justificativa: <b>" + solicitacao.getDescricao() + "</b><br><br>" +
			"foi analisada por <b>" + pessoaDao.findNomeByIdentificador(solicitacao.getUsuarioUltimaAlteracao()) + 
			"</b>, no dia <b>" + StringUtil.formataData(new Date()) + "</b>, na qual " +
			"apresenta a situação atual de <b>" + solicitacao.getSituacao().getDescricaoStatus() + "</b>.";
		
		
		CorreioEletronico ce = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(solicitacao.getRelacionamento().getSubPapel().getPessoa().getId());
		String contato = ce.getDsCorreioEletronico();
		
		enviarEmail(contato,"Solicitação de Mudança de Área Básica", conteudo);
	}
	
	/**
	 * Responsável por enviar um email de notificação ao coordenador de área de avaliação
	 * 
	 * @param solicitacao
	 * @throws DAOException 
	 */
	protected void notificarCoordenadorArea(SolicitacaoCoordenador solicitacao) throws DAOException{
		String conteudo = 
			"Caro Coordenador de Área de Avaliação,<br><br>" +
			"Uma solicitação de mudança de área básica, com os seguintes dados:<br><br>" +
			"Instituição de Ensino: <b>" + solicitacao.getIes().getNmPessoa() + "</b><br>" +
			"Programa: <b>" + solicitacao.getPrograma().getDescricao() + "</b><br>" +
			"Área Básica: <b>" + solicitacao.getSolicitacaoAlteracaoPrograma().getAreaAntiga().getCodigoNome() + "</b><br>" +
			"Nova Área Básica: <b>" + solicitacao.getSolicitacaoAlteracaoPrograma().getNovaAreaConhecimento().getCodigoNome() + "</b><br>" +
			"Data da Solicitação: <b>" + StringUtil.formataData(solicitacao.getDataSolicitacao()) + "</b><br>" +
			"Justificativa: <b>" + solicitacao.getDescricao() + "</b><br><br>" +
			"foi analisada por <b>" + pessoaDao.findNomeByIdentificador(solicitacao.getUsuarioUltimaAlteracao()) + 
			"</b>, no dia <b>" + StringUtil.formataData(new Date()) + "</b>, na qual " +
			"apresenta a situação atual de <b>" + solicitacao.getSituacao().getDescricaoStatus() + "</b>.";
		
		
		
		CorreioEletronico email = correioEletronicoDao.findCorreioEletronicoByPessoa(solicitacao.getSolicitacaoAlteracaoPrograma().getAreaAntiga().getAreaAvaliacao().getCoordenador().getId());		
		enviarEmail(email.getDsCorreioEletronico(), "Solicitação de Mudança de Área Básica", conteudo);
		
	}
	
}
