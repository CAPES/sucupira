package br.gov.capes.sucupira.pcn.negocio;

import java.util.Date;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dao.SolicitacaoCancelamentoPropostaDao;
import br.gov.capes.sucupira.pcn.dominio.DocumentoSolicitacaoCancelamentoProposta;
import br.gov.capes.sucupira.pcn.dominio.HistoricoSolCancelamento;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocumento;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.SolicitacaoCancelamentoProposta;
import br.gov.capes.sucupira.pcn.dominio.StatusSolicitacaoCancelamento;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.helper.PropostaProgramaHelper;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador responsável por realizar as operações 
 * @author thiagoad
 *
 */
@Stateless
public class ProcessadorSolicitacaoCancelamentoProposta extends ProcessadorSucupira{

	/** Responsável pela inserção, remoção e recuperação de arquivos do banco de dados*/
	@Inject
	private EnvioArquivoService service;

	@EJB
	private ProcessadorPropostaPrograma processadorProposta;
	
	private long gerarNumeroSolicitacaoProposta(SolicitacaoCancelamentoProposta solicitacaoCancelamento){
		return getDao(SolicitacaoCancelamentoPropostaDao.class).findMaxNumeroSolicitacaoByAno(solicitacaoCancelamento.getAno()) + 1;
	}
	
	private void validarSolicitacao(PropostaPrograma p) throws NegocioException{

		if(getDao(SolicitacaoCancelamentoPropostaDao.class).existeSolicitacaoCancelamentoByProposta(p.getId())){
			throw new NegocioException("Uma solicitação de cancelamento já foi enviada para a proposta "+p.getNumeroAno()+".");
		}
		
		PropostaSituacao sitAtual = getGenericDao().findByPrimaryKey(p).getSituacao();
		
		if(sitAtual.getTipo().isPropostaCancelada()){
			throw new NegocioException("A proposta " + p.getNumeroAno() + " encontra-se na situação "+TipoSituacaoProposta.PROPOSTA_CANCELADA_DESC+".");
		}
		
		if (sitAtual.getTipo().isEmPreenchimento() || sitAtual.getTipo().isEnviada()){
			throw new NegocioException("Só é possível solicitar o cancelamento de propostas que tenham sido homologadas pela Pró-Reitoria.");
		}else if (!PropostaProgramaHelper.isSituacaoPermitidaCancelamento(sitAtual.getTipo().getId())){
			throw new NegocioException("Não é possível solicitar o cancelamento da proposta de programa.");
		}
	}
	
	public void solicitar(SolicitacaoCancelamentoProposta solicitacaoCancelamento, Arquivo documento) throws NegocioException, DAOException{
		
		validarSolicitacao(solicitacaoCancelamento.getPropostaPrograma());
		
		//Gerar um numero para a proposta
		solicitacaoCancelamento.setAno(CalendarUtil.getAnoAtual());
		solicitacaoCancelamento.setNumero(gerarNumeroSolicitacaoProposta(solicitacaoCancelamento));
		solicitacaoCancelamento.setDataSolicitacao(new Date());
		
		solicitacaoCancelamento.setDsUsuarioUltimaAlteracao(solicitacaoCancelamento.getPessoaFisica().getDsIdentificadorRegistrado());
		save(solicitacaoCancelamento);
		
		if(documento!=null)
			salvarDocumento(documento, solicitacaoCancelamento);
		HistoricoSolCancelamento situacao = salvarHistorico(solicitacaoCancelamento, solicitacaoCancelamento.getDescricao(), StatusSolicitacaoCancelamento.AGUARDANDO_HOMOLOGACAO);
		atualizarSituacaoSolicitacao(solicitacaoCancelamento, situacao);
		
		solicitacaoCancelamento.setSituacaoAtualSolicitacao(situacao);
		
		solicitacaoCancelamento.setPropostaPrograma(getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(solicitacaoCancelamento.getPropostaPrograma().getId()));
		enviarEmail(solicitacaoCancelamento);
	}
	
	/**
	 * Método que realiza a homologação de uma solicitação de cancelamento.
	 * @param solicitacaoCancelamento
	 * @param justificativa
	 * @param documento
	 * @throws NegocioException
	 * @throws Exception
	 */
	public void homologar(SolicitacaoCancelamentoProposta solicitacaoCancelamento, String justificativa, Arquivo documento) throws NegocioException, Exception{
		if(!getDao(SolicitacaoCancelamentoPropostaDao.class).existeSolicitacaoCancelamentoByProposta(solicitacaoCancelamento.getPropostaPrograma().getId()))
			throw new NegocioException("Para realizar a homologação da solicitação de cancelamento, é necessário que a mesma esteja com a situação de " +StatusSolicitacaoCancelamento.getDescricao(StatusSolicitacaoCancelamento.AGUARDANDO_HOMOLOGACAO) + ".");
		
		solicitacaoCancelamento.setPropostaPrograma(getGenericDao().findByPrimaryKey(solicitacaoCancelamento.getPropostaPrograma()));
		
		PropostaSituacao sitAtual = solicitacaoCancelamento.getPropostaPrograma().getSituacao();
		
		if(sitAtual.getTipo().isPropostaCancelada()){
			throw new NegocioException("A proposta " + solicitacaoCancelamento.getPropostaPrograma().getNumeroAno() + " encontra-se na situação "+TipoSituacaoProposta.PROPOSTA_CANCELADA_DESC+".");
		}
		
		solicitacaoCancelamento.getPropostaPrograma().setJustificativa(justificativa);
		solicitacaoCancelamento.getPropostaPrograma().setDocumentos(getGenericDao().findByField(PropostaDocumento.class, "proposta.id", solicitacaoCancelamento.getPropostaPrograma().getId()));
		processadorProposta.cancelarPropostaPrograma(solicitacaoCancelamento, documento);
		
		if(documento!=null)
			salvarDocumento(documento, solicitacaoCancelamento);
		HistoricoSolCancelamento situacao = salvarHistorico(solicitacaoCancelamento, solicitacaoCancelamento.getDescricao(), StatusSolicitacaoCancelamento.HOMOLOGADO);
		atualizarSituacaoSolicitacao(solicitacaoCancelamento, situacao);
		
	}
	
	/**
	 * Método que realiza a recusa de uma solicitação de cancelamento de proposta.
	 * @param solicitacaoCancelamento
	 * @param justificativa
	 * @param documento
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void recusar(SolicitacaoCancelamentoProposta solicitacaoCancelamento, String justificativa, Arquivo documento) throws NegocioException, DAOException{
		ListaMensagens erros = new ListaMensagens();
		if(!getDao(SolicitacaoCancelamentoPropostaDao.class).existeSolicitacaoCancelamentoByProposta(solicitacaoCancelamento.getPropostaPrograma().getId())){
			erros.addErro("Para realizar a recusa da solicitação de cancelamento, é necessário que a mesma esteja com a situação de " +StatusSolicitacaoCancelamento.getDescricao(StatusSolicitacaoCancelamento.AGUARDANDO_HOMOLOGACAO) + ".");
			throw new NegocioException(erros);
		}
		if(documento!=null)
			salvarDocumento(documento, solicitacaoCancelamento);
		HistoricoSolCancelamento situacao = salvarHistorico(solicitacaoCancelamento, justificativa, StatusSolicitacaoCancelamento.RECUSADO);
		atualizarSituacaoSolicitacao(solicitacaoCancelamento, situacao);
		
		solicitacaoCancelamento.setSituacaoAtualSolicitacao(situacao);
		
		solicitacaoCancelamento.setPropostaPrograma(getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(solicitacaoCancelamento.getPropostaPrograma().getId()));
		enviarEmail(solicitacaoCancelamento);
	}
	
	
	
	
	/**
	 * Método que realiza a atualização da solicitação de cancelamento para uma determinada situação passada como parâmetro.
	 * @param solicitacaoCancelamento
	 * @param situacao
	 * @throws DAOException
	 */
	private void atualizarSituacaoSolicitacao(SolicitacaoCancelamentoProposta solicitacaoCancelamento, HistoricoSolCancelamento situacao) throws DAOException {
		getGenericDao().updateField(SolicitacaoCancelamentoProposta.class, solicitacaoCancelamento.getId(), "situacaoAtualSolicitacao.id", situacao.getId());
	}
	
	/**
	 * Método que realiza o salvamento de um documento associado a uma solicitação de cancelamento de proposta.
	 * @param documento
	 * @param solicitacaoCancelamento
	 * @throws DAOException
	 */
	private void salvarDocumento(Arquivo documento, SolicitacaoCancelamentoProposta solicitacaoCancelamento) throws DAOException{
		solicitacaoCancelamento.setPessoaFisica(getGenericDao().findByPrimaryKey(solicitacaoCancelamento.getPessoaFisica()));
		long idDocumento = service.inserirArquivo(documento, solicitacaoCancelamento.getPessoaFisica().getId(), solicitacaoCancelamento.getPessoaFisica().getNmPessoa(), TipoDocumento.ARQUIVO_ANEXO_SOLICITACAO);
		DocumentoSolicitacaoCancelamentoProposta doc = new DocumentoSolicitacaoCancelamentoProposta();
		doc.setIdDocumento(idDocumento);
		doc.setSolicitacaoCancelamento(solicitacaoCancelamento);
		doc.setDsUsuarioUltimaAlteracao(solicitacaoCancelamento.getPessoaFisica().getDsIdentificadorRegistrado());
		save(doc);
	}
	
	/**
	 * Realiza a inserção de um novo registro de histórico de solicitação de cancelamento de proposta.
	 * @param solicitacaoCancelamento
	 * @param descricao
	 * @param statusSolicitacaoCancelamento
	 * @return
	 * @throws DAOException
	 */
	private HistoricoSolCancelamento salvarHistorico(SolicitacaoCancelamentoProposta solicitacaoCancelamento, String descricao, int statusSolicitacaoCancelamento) throws DAOException{

		HistoricoSolCancelamento situacao = new HistoricoSolCancelamento();
		situacao.setDataSituacao(new Date());
		
		situacao.setObservacao(descricao);
		if (getUsuarioLogado() != null)
			situacao.setPessoaFisica(getUsuarioLogado().getPessoaFisica());
		else {
			situacao.setPessoaFisica(getUsuarioPublico().getPessoaFisica());
			situacao.setDsUsuarioUltimaAlteracao(getUsuarioPublico().getPessoaFisica().getDsIdentificadorRegistrado());
		}
		situacao.setSolicitacao(solicitacaoCancelamento);
		situacao.setStatus(statusSolicitacaoCancelamento);
		save(situacao);
		
		return situacao;
	}
	
	private void enviarEmail(SolicitacaoCancelamentoProposta solicitacaoCancelamento){
		String intro = "Prezado(a),<br><br>" +
				"Sua solicitação de cancelamento de proposta de curso novo, com os seguintes dados:<br><br>";
		String conteudo = 
				"Número/Ano da Solicitação: <b>" +  solicitacaoCancelamento.getNumeroAno() + "</b></br>" +
				"Número/Ano da Proposta: <b>" + solicitacaoCancelamento.getPropostaPrograma().getNumeroAno() + "</b><br>" +
				"Instituição de Ensino: <b>" + solicitacaoCancelamento.getPropostaPrograma().getIntituicaoEnsino().getInstituicao().getNomeSigla() + "</b><br>" +
				"Programa: <b>" + solicitacaoCancelamento.getPropostaPrograma().getDescricaoPrograma() + "</b><br>" +
				"Área Básica: <b>" + solicitacaoCancelamento.getPropostaPrograma().getAreaConhecimento().getNome() + "</b><br>" +
				"Área de Avaliação: <b>" + solicitacaoCancelamento.getPropostaPrograma().getAreaAvaliacao().getNome() + "</b><br>" +
				"Coordenador(a): <b>" + solicitacaoCancelamento.getPropostaPrograma().getPessoa().getNmPessoa() + "</b><br>" +
				"Data do envio da Proposta: <b>" + StringUtil.formataData(solicitacaoCancelamento.getPropostaPrograma().getSituacao().getDataCadastro()) + "</b><br>" +
				"Situação da Proposta: <b>" + solicitacaoCancelamento.getPropostaPrograma().getSituacao().getTipo().getNome() + "</b><br><br>";
		
		if(StatusSolicitacaoCancelamento.AGUARDANDO_HOMOLOGACAO == solicitacaoCancelamento.getSituacaoAtualSolicitacao().getStatus())
			conteudo += "foi solicitada homologação em <b>" + StringUtil.formataData(solicitacaoCancelamento.getSituacaoAtualSolicitacao().getDataSituacao()) + "</b>.<br><br>";
		else if(StatusSolicitacaoCancelamento.RECUSADO == solicitacaoCancelamento.getSituacaoAtualSolicitacao().getStatus())
			conteudo += "foi recusada em <b>" + StringUtil.formataData(solicitacaoCancelamento.getSituacaoAtualSolicitacao().getDataSituacao()) + "</b>.<br><br>";
		
		enviarEmail(getDao(CorreioEletronicoDao.class).
				findEmailPrincipal(solicitacaoCancelamento.getPessoaFisica().getId()), 
				"Solicitação de Cancelamento de Proposta de Cursos Novos", intro + conteudo);
	}
}
