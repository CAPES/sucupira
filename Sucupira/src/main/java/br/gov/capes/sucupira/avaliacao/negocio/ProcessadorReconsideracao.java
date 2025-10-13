package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dao.SituacaoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.ReconsideracaoDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve a solicitação 
 * de reconsideração de propostas
 * 
 * @author Jusabe Samuel, Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorReconsideracao extends ProcessadorSucupira{
	
	/** Responsável por realizar as validações de negócio em comum em relação a avaliação */
	@Inject
	private ProcessadorAvaliacaoHelper processadorAvaliacaoHelper;

	/** Responsável por realizar as validações de regra de negócio em relação a proposta de 
	 * programa */
	@Inject
	private ProcessadorPropostaPrograma processadorProposta;
	
	/** Responsável por realizar as validações de regra de negócio de proposta Minter/Dinter */
	@Inject
	private ProcessadorPropostaMinterDinter processadorMinterDinter;
	
	/** Responsável por realizar as validações de regra de negócio de ficha */
	@Inject
	private ProcessadorPreenchimentoFicha processadorFicha;
	
	/** Responsável pelo envio de arquivo */
	@Inject
	private EnvioArquivoService envioArquivoService;
	
	/** Responsável por realizar as validações de regra de negócio em relação a avaliação do programa */
	@Inject
	private ProcessadorSituacaoAvaliacaoPrograma processadorAvaliacaoPrograma;
	
	private static final Logger LOGGER =  LoggerFactory.getLogger(ProcessadorReconsideracao.class); 
	
	/**
	 * Valida o envio de solicitação de reconsideração
	 * 
	 * @param ficha
	 * @param justificativa
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void validateSolicitacao(AbstractFichaAvaliacao ficha) throws DAOException, NegocioException{
		if(!processadorAvaliacaoHelper.isPeriodoReconsideracao(ficha)){
			
			if (getDao(ReconsideracaoDao.class).existeReconsideracao(ficha.getId())){
				if(ficha.isAvaliacaoPrograma()){
					EtapaAvaliacao etapaAvaliacao = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(((FichaAvaliacaoPrograma)ficha).getPreenchimentoFicha().getId());
					AvaliacaoPrograma avaliacao = getDao(AvaliacaoProgramaDao.class).findByProgramaPeriodo(((FichaAvaliacaoPrograma)ficha).getPrograma().getId(), etapaAvaliacao.getPeriodoAvaliacao().getId());
					SituacaoAvaliacaoPrograma sitAval = getDao(SituacaoAvaliacaoProgramaDao.class).findAtualByAvaliacaoPrograma(avaliacao.getId());
					
					if (!(sitAval.getTipo().isResultadoPublicadoAnalise() || sitAval.getTipo().isRetornadaProReitoria()))
						throw new NegocioException("A Avaliação de Programa já possui uma solicitação de reconsideração.");
				} else if (ficha.isAvaliacaoCursosNovos()){
					PropostaSituacao sitAtual = getDao(PropostaSituacaoDao.class).findSituacaoAtualPropostaPrograma(((FichaAvaliacaoProposta) ficha).getProposta().getId());
					
					if (!(sitAtual.getTipo().isResultadoPublicadoAnalise() || sitAtual.getTipo().isRetornadaReconsideracaoProReitoria()))
						throw new NegocioException("A proposta já possui uma solicitação de reconsideração.");
				} else {
					throw new NegocioException("O projeto já possui uma solicitação de reconsideração.");
				}
			}
		}
	}
	
	/**
	 * Verifica se os campos campos obrigatórios foram preenchidos
	 * 
	 * @param ficha
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void validate(AbstractFichaAvaliacao ficha) throws DAOException, NegocioException{
		if(!processadorAvaliacaoHelper.isPeriodoReconsideracao(ficha))
			throw new NegocioException("A proposta já possui uma solicitação de reconsideração.");
	}
	
	/**
	 * Responsável por solicitar a reconsideração de uma ficha/proposta
	 * 
	 * @param ficha
	 * @param justificativa
	 * @throws ServicoDocumentosException 
	 * @throws ArqException 
	 */
	public void solicitar(AbstractFichaAvaliacao ficha, String justificativa, List<Arquivo> documentos) throws ArqException, ServicoDocumentosException{
		validateSolicitacao(ficha);
		
		if(ValidatorUtil.isEmpty(justificativa))
			throw new NegocioException(MensagensArquitetura.CAMPO_OBRIGATORIO, "Justificativa");
		
		Reconsideracao reconsideracao = new Reconsideracao();
		reconsideracao.setPreenchimentoFicha(ficha.getPreenchimentoFicha());
		reconsideracao.setParecer(justificativa);
		reconsideracao.setAprovadaDoutoradoB(2);
		reconsideracao.setAprovadaDoutoradoCtcB(2);
		reconsideracao.setAprovadaMestradoB(2);
		reconsideracao.setAprovadaMestradoCtcB(2);
		
		if(ficha.isAvaliacaoCursosNovos())
			reconsideracao.setPessoa(getUsuarioPublico().getPessoaFisica());
		else
			reconsideracao.setPessoa(getUsuarioLogado().getPessoaFisica());
		
		save(reconsideracao);

		verificaDocumentos(documentos, reconsideracao);
		

		long situacaoAvaliacao = 0;
		if(ficha.isAvaliacaoCursosNovos())
			situacaoAvaliacao = TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO;
		else if (ficha.isAvaliacaoMinterDinter())
			situacaoAvaliacao = TipoSituacaoProjeto.SOLICITADO_RECONSIDERACAO;
		else if (ficha.isAvaliacaoPrograma())
			situacaoAvaliacao = TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_ENVIADA_PRO_REITORIA;
		
		atualizarSituacaoPropostaFicha(ficha, reconsideracao, situacaoAvaliacao);
		processadorFicha.atualizarSituacaoPreenchimento(ficha, TipoSituacaoFichaPreenchida.RECONSIDERACAO_ENVIADA);
	}
	
	public void verificaDocumentos(List<Arquivo> documentos, Reconsideracao reconsideracao) throws ArqException, ServicoDocumentosException {
		List<ReconsideracaoDocumento> arquivosAssociados = getGenericDao().findByField(ReconsideracaoDocumento.class, "reconsideracao.id", reconsideracao.getId());
		
		for (Arquivo arq : documentos) {
			boolean existe = false;
			for (ReconsideracaoDocumento associacao : arquivosAssociados) {
				if (arq.getId() == associacao.getIdDocumento()) {
					existe = true;
					break;
				}
			}
			if (!existe){
				long idDocumento = anexarArquivoReconsideracao(arq, TipoDocumento.RECONSIDERACAO_AVALIACAO_PROGRAMA);
				for (ReconsideracaoDocumento associacao : arquivosAssociados) {
					if (idDocumento == associacao.getIdDocumento()) {
						existe = true;
						break;
					}
				}
				
				if(!existe){
					ReconsideracaoDocumento recDoc = new ReconsideracaoDocumento();
					recDoc.setIdDocumento(idDocumento);
					recDoc.setReconsideracao(reconsideracao);
					recDoc.setArquivo(arq);
					save(recDoc);
				}
			}
		}
		
		for (ReconsideracaoDocumento arqRec : arquivosAssociados) {
			boolean existe = false;
			for (Arquivo arq : documentos) {
				if (arq.getId() == arqRec.getIdDocumento()) {
					existe = true;
					break;
				}
			}
			if (!existe) {
				remove(arqRec);
			}
		}
	}
	
	/**
	 * Responsável por homologar a reconsideração da proposta
	 * 
	 * @param reconsideracao
	 * @param proposta
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void homologar(Reconsideracao reconsideracao, List<Arquivo> documentos) throws DAOException, NegocioException{
		AbstractFichaAvaliacao ficha = getFicha(reconsideracao.getPreenchimentoFicha());
		genericDao.detach(ficha.getPreenchimentoFicha().getReconsideracao());
		
		validate(ficha);
		
		save(reconsideracao);
	
		try {
			if(ValidatorUtil.isNotEmpty(documentos))
				verificaDocumentos(documentos, reconsideracao);
		} catch (ArqException e) {
			throw new DAOException(e);
		} catch (ServicoDocumentosException e) {
			LOGGER.error("Erro no serviço de docuemntos", e);
			throw new NegocioException("Ocorreu um problema ao acessar o Serviço de Documentos");
		}
		
		long situacaoAvaliacao = 0;
		if(ficha.isAvaliacaoCursosNovos())
			situacaoAvaliacao = TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA;
		else if (ficha.isAvaliacaoMinterDinter())
			situacaoAvaliacao = TipoSituacaoProjeto.ANALISADA_RECONSIDERACAO_PRO_REITORIA;
		else if (ficha.isAvaliacaoPrograma())
			situacaoAvaliacao = TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA;
		
		atualizarSituacaoPropostaFicha(getFicha(reconsideracao.getPreenchimentoFicha()), reconsideracao, situacaoAvaliacao);
		processadorFicha.atualizarSituacaoPreenchimento(ficha, TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO);
	}
	
	/**
	 * Responsável por recusar a reconsideração da proposta
	 * 
	 * @param reconsideracao
	 * @param proposta
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void recusar(Reconsideracao reconsideracao, List<Arquivo> documentos) throws DAOException, NegocioException{
		AbstractFichaAvaliacao ficha = getFicha(reconsideracao.getPreenchimentoFicha());
		genericDao.detach(ficha.getPreenchimentoFicha().getReconsideracao());
		
		validate(ficha);
		
		save(reconsideracao);
		
		try {
			if(ValidatorUtil.isNotEmpty(documentos))
				verificaDocumentos(documentos, reconsideracao);
		} catch (ArqException e) {
			throw new DAOException(e);
		} catch (ServicoDocumentosException e) {
			LOGGER.error("Erro no serviço de docuemntos", e);
			throw new NegocioException("Ocorreu um problema ao acessar o Serviço de Documentos");
		}
		
		long situacaoAvaliacao = 0;
		if(ficha.isAvaliacaoCursosNovos())
			situacaoAvaliacao = TipoSituacaoProposta.RECUSADA_RECONSIDERACAO_PRO_REITORIA;
		else if (ficha.isAvaliacaoMinterDinter())
			situacaoAvaliacao = TipoSituacaoProjeto.RECUSADA_RECONSIDERACAO_PRO_REITORIA;
		else if (ficha.isAvaliacaoPrograma())
			situacaoAvaliacao = TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_RECUSADA_PRO_REITORIA;
				
		atualizarSituacaoPropostaFicha(getFicha(reconsideracao.getPreenchimentoFicha()), reconsideracao, situacaoAvaliacao);
	}
	
	/**
	 * Responsável por retornar a reconsideração da avaliação de programa
	 * 
	 * @param reconsideracao
	 * @param proposta
	 * @throws ServicoDocumentosException 
	 * @throws ArqException 
	 */
	public void retornar(Reconsideracao reconsideracao, List<Arquivo> documentos) throws ArqException, ServicoDocumentosException{
		AbstractFichaAvaliacao ficha = getFicha(reconsideracao.getPreenchimentoFicha());
		genericDao.detach(ficha.getPreenchimentoFicha().getReconsideracao());
		
		
		validate(ficha);
		
		if(ValidatorUtil.isEmpty(reconsideracao.getParecerProReitor()) || (ValidatorUtil.isEmpty(reconsideracao.getParecer())))
			throw new NegocioException(MensagensArquitetura.CAMPO_OBRIGATORIO, "Justificativa");
		
		save(reconsideracao);
		
		verificaDocumentos(documentos, reconsideracao);
		
		long situacaoAvaliacao = 0;
		if(ficha.isAvaliacaoCursosNovos())
			situacaoAvaliacao = TipoSituacaoProposta.RETORNADA_RECONSIDERACAO_PRO_REITORIA;
		else if (ficha.isAvaliacaoPrograma())
			situacaoAvaliacao = TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_RETORNADA_PRO_REITORIA;
		
		atualizarSituacaoPropostaFicha(ficha, reconsideracao, situacaoAvaliacao);
		processadorFicha.atualizarSituacaoPreenchimento(ficha, TipoSituacaoFichaPreenchida.RECONSIDERACAO_ENVIADA);
	}
	
	public void responder(AbstractFichaAvaliacao ficha, String justificativa, List<Arquivo> documentos, Reconsideracao reconsideracao) throws ArqException, ServicoDocumentosException{
		validateSolicitacao(ficha);
		
		if(ValidatorUtil.isEmpty(justificativa))
			throw new NegocioException(MensagensArquitetura.CAMPO_OBRIGATORIO, "Justificativa");
		
		reconsideracao.setParecer(justificativa);
		save(reconsideracao);
		
		verificaDocumentos(documentos, reconsideracao);
		
		if(ficha.isAvaliacaoPrograma()){
			atualizarSituacaoPropostaFicha(ficha, reconsideracao, TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_ENVIADA_PRO_REITORIA);
		} else if (ficha.isAvaliacaoCursosNovos()){
			atualizarSituacaoPropostaFicha(ficha, reconsideracao, TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO);
		}
		processadorFicha.atualizarSituacaoPreenchimento(ficha,TipoSituacaoFichaPreenchida.RECONSIDERACAO_ENVIADA);
	}
	
	/**
	 * Responsável por retornar uma ficha de avaliação
	 * 
	 * @param ficha
	 * @return
	 * @throws DAOException
	 */
	private AbstractFichaAvaliacao getFicha(FichaAvaliacaoPreenchida ficha) throws DAOException{
		return processadorAvaliacaoHelper.getFicha(ficha);
	}
	
	/**
	 * Responsável por atualizar as situações da proposta e da ficha de avaliação, 
	 * respectivamente
	 * 
	 * @param ficha
	 * @param situacaoProposta
	 * @param situacaoFicha
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void atualizarSituacaoPropostaFicha(AbstractFichaAvaliacao ficha, Reconsideracao reconsideracao, long situacaoProposta) throws DAOException, NegocioException {
		if(ficha.isAvaliacaoCursosNovos()){
			PropostaPrograma proposta = getGenericDao().findByPrimaryKey(PropostaPrograma.class, ((FichaAvaliacaoProposta)ficha).getProposta().getId());
			proposta.setIntituicaoEnsino(getDao(PropostaInstituicaoEnsinoDao.class).findPrincipalByProposta(proposta.getId()));
			
			if(ValidatorUtil.isNotEmpty(reconsideracao.getParecerProReitor())){
				proposta.getSituacao().setDescricao(reconsideracao.getParecer());
				update(proposta.getSituacao());
				proposta.setJustificativa(reconsideracao.getParecerProReitor());
			}else
				proposta.setJustificativa(reconsideracao.getParecer());
			
			processadorProposta.atualizarSituacao(proposta, situacaoProposta);
		}else if(ficha.isAvaliacaoMinterDinter()){
			PropostaMinterDinter proposta = getGenericDao().findByPrimaryKey(PropostaMinterDinter.class, ((FichaAvaliacaoMinterDinter)ficha).getProposta().getId());
			
			if(ValidatorUtil.isNotEmpty(reconsideracao.getParecerProReitor())){
				proposta.getSituacao().setDescricao(reconsideracao.getParecer());
				update(proposta.getSituacao());
				proposta.setJustificativa(reconsideracao.getParecerProReitor());
			}else
				proposta.setJustificativa(reconsideracao.getParecer());
			
			processadorMinterDinter.atualizarSituacao(proposta, situacaoProposta);
		}else if(ficha.isAvaliacaoPrograma()){
			EtapaAvaliacao etapaAvaliacao = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(((FichaAvaliacaoPrograma)ficha).getPreenchimentoFicha().getId());
			AvaliacaoPrograma avaliacao = getDao(AvaliacaoProgramaDao.class).findByProgramaPeriodo(((FichaAvaliacaoPrograma)ficha).getPrograma().getId(), etapaAvaliacao.getPeriodoAvaliacao().getId());
			SituacaoAvaliacaoPrograma sitAval = getDao(SituacaoAvaliacaoProgramaDao.class).findAtualByAvaliacaoPrograma(avaliacao.getId());
			
			if(ValidatorUtil.isNotEmpty(reconsideracao.getParecerProReitor())){
				avaliacao.setSituacao(sitAval);
				avaliacao.getSituacao().setDescricao(reconsideracao.getParecerProReitor());
				update(avaliacao.getSituacao());
				processadorAvaliacaoPrograma.atualizarSituacao(avaliacao, new TipoSituacaoAvaliacaoPrograma(situacaoProposta), reconsideracao.getParecerProReitor());
			} else {
				processadorAvaliacaoPrograma.atualizarSituacao(avaliacao, new TipoSituacaoAvaliacaoPrograma(situacaoProposta), reconsideracao.getParecer());
			}
		}
	}
	
	/**
	 * Método responsável por associar um arquivo a Diligência
	 * 
	 * @param documento
	 * @throws NegocioException
	 */
	private void validarArquivo(Arquivo documento) throws NegocioException{
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (ValidatorUtil.isEmpty(documento))
			lista.addErro("Não foi encontrado arquivo para associar/desassociar a reconsideração.");
		else {
			if (ValidatorUtil.isEmpty(documento.getNome()))
				lista.addErro("Não foi possivel associar/desassociar um arquivo sem nome.");
		}
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	/**
	 * Responsável por recuperar o arquivo para envio
	 * 
	 * @param idArquivo
	 * @return
	 * @throws DAOException
	 * @throws ServicoDocumentosException
	 */
	private Arquivo getArquivo(long idArquivo) throws DAOException, ServicoDocumentosException {
		if(idArquivo == 0)
			return null;
		
		Map<String, Object> info = envioArquivoService.infoArquivo(idArquivo);
		
		if(info == null || info.isEmpty() || info.get("nome") == null)
			return null;
		
		Arquivo arquivo = new Arquivo(info);
		
		return arquivo;
	}
	
	/**
	 * Método responsável pelo anexo de arquivo para envio
	 * 
	 * @param documento
	 * @param tipoDocumento
	 * @throws DAOException
	 * @throws ArqException
	 * @throws ServicoDocumentosException
	 */
	public long anexarArquivoReconsideracao(Arquivo documento, long tipoDocumento) throws DAOException, ArqException, ServicoDocumentosException {
		validarArquivo(documento);
		
		PessoaFisica pessoa = new PessoaFisica();
		
		if (getUsuarioLogado() != null)
			pessoa = getUsuarioLogado().getPessoaFisica();
		else if (getUsuarioPublico() != null)
			pessoa = getUsuarioPublico().getPessoaFisica();
		else
			throw new NegocioException("Não foi possível recuperar as informações do usuário logado.");
		
		
		long idDocumento = envioArquivoService.inserirArquivo(documento,pessoa.getId(),pessoa.getNmPessoa(),tipoDocumento);
		
		Arquivo arq = getArquivo(idDocumento);
		
		if (arq != null){
			if(arq.getTipo() != tipoDocumento){
				idDocumento = 0;
				throw new NegocioException("Não foi possível realizar o upload do arquivo, pois o mesmo " +
						   "já se encontra associado a outro tipo de documento na base de dados.");
			}
		} else {
			throw new NegocioException("Não foi possível recuperar as informações do arquivo.");
		}
		
		documento.setId(idDocumento);
		
		return idDocumento;
	}
	
	/**
	 * Método responsável pela adição de arquivo em anexo para envio
	 * 
	 * @param reconsideracao
	 * @param documento
	 * @param tipoDocumento
	 * @throws ArqException
	 * @throws ServicoDocumentosException
	 */
	public void adicionarArquivoReconsideracao(Reconsideracao reconsideracao, Arquivo documento, long tipoDocumento) throws ArqException, ServicoDocumentosException{
		
		if (ValidatorUtil.isNotEmpty(reconsideracao)){
			anexarArquivoReconsideracao(documento, tipoDocumento);
			
			List<ReconsideracaoDocumento> docReconsideracao = getGenericDao().findByFields(ReconsideracaoDocumento.class, new String[]{"reconsideracao.id","idDocumento"}, new Object[]{reconsideracao.getId(), documento.getId()});
			
			if (docReconsideracao.size() > 0)
				throw new NegocioException("O arquivo já foi anexado ao pedido de reconsideração anteriormente.");
			
			ReconsideracaoDocumento recDoc = new ReconsideracaoDocumento();
			recDoc.setIdDocumento(documento.getId());
			recDoc.setReconsideracao(reconsideracao);
			
			save(recDoc);
			reconsideracao.getDocumentos().add(recDoc);
		} else 
			throw new NegocioException("Não foi possível encontrar as informações referentes ao pedido de reconsideração.");
		
	}
	
	/**
	 * Método responsável pela remoção de arquivos em anexo para envio
	 * 
	 * @param reconsideracao
	 * @param documento
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public void removerArquivoReconsideracao(Reconsideracao reconsideracao, Arquivo documento) throws NegocioException, DAOException {
		
		AbstractFichaAvaliacao ficha = getFicha(reconsideracao.getPreenchimentoFicha());
		
		validate(ficha);
		validarArquivo(documento);
		
		if (ValidatorUtil.isNotEmpty(reconsideracao)){
			List<ReconsideracaoDocumento> recDoc = getGenericDao().findByFields(ReconsideracaoDocumento.class, new String[]{"reconsideracao.id","idDocumento"}, new Object[]{reconsideracao.getId(), documento.getId()});
			
			if (ValidatorUtil.isEmpty(recDoc))
				throw new NegocioException("Não foi encontrada a associado entre o arquivo informado e o pedido de reconsideração.");
			else if (recDoc.size() == 1){
				ReconsideracaoDocumento reconDoc = recDoc.get(0);
				remove(reconDoc);
				reconsideracao.getArquivos().remove(reconDoc);
			}
		} else {
			throw new NegocioException("Não foi possível encontrar as informações referentes ao pedido de reconsideração.");
		}
		
		
	}
}