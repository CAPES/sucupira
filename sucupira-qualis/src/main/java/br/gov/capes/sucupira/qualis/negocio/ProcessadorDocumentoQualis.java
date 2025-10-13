package br.gov.capes.sucupira.qualis.negocio;

import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.hibernate.exception.ConstraintViolationException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.qualis.dao.DocumentoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dominio.DocumentoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.HistoricoAlteracaoDocumentoClassificacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve os documentos vinculados ao Qualis.
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorDocumentoQualis extends ProcessadorSucupira{
	
	/** Responsável pela inserção, remoção e recuperação de arquivos do banco de dados*/
	@Inject
	private EnvioArquivoService service;
	
	/**
	 * Responsável por inserir uma arquivo no banco.
	 * 
	 * @param faseEventoArea
	 * @param documento
	 * @param tipoDocumento
	 * @return
	 * @throws Exception
	 */
	private DocumentoClassificacao inserirArquivo(FaseEventoArea faseEventoArea, Arquivo documento, long tipoDocumento) throws Exception{
		DocumentoClassificacao documentoClassificacao = new DocumentoClassificacao();

		long idDocumento = service.inserirArquivo(documento, getUsuarioLogado().getPessoaFisica().getId(), getUsuarioLogado().getPessoaFisica().getNmPessoa(), tipoDocumento);

		Arquivo arq = getArquivo(idDocumento);
		if(arq.getTipo() != tipoDocumento){
			idDocumento = 0;
			throw new NegocioException("Não é possível realizar o upload do arquivo, pois o mesmo " +
					"já se encontra associado a outro tipo de documento na base de dados.");
		}

		documento.setId(idDocumento);

		documentoClassificacao.setId(getDao(DocumentoClassificacaoDao.class).findIdDocumento(faseEventoArea.getId(), idDocumento));
		documentoClassificacao.setFaseEventoArea(faseEventoArea);
		documentoClassificacao.setIdDocumento(idDocumento);

		Arquivo arquivo = getArquivo(documentoClassificacao.getIdDocumento());

		if(documentoClassificacao.getIdDocumento() == idDocumento && arquivo.getTipo() != tipoDocumento){
			documentoClassificacao.setIdDocumento(0);
			idDocumento = 0;
			throw new NegocioException("Não é possível realizar o upload do arquivo, pois o mesmo " +
					"já se encontra associado a outro tipo de documento na base de dados.");
		}
		
		return documentoClassificacao;
	}
	
	/**
	 * Responsável por cadastrar um documento vinculado a uma classificação de veículos.
	 * 
	 * @throws DAOException 
	 */
	public void cadastrar(FaseEventoArea faseEventoArea, Arquivo documento, long tipoDocumento) throws NegocioException, Exception{
		DocumentoClassificacao documentoClassificacao = inserirArquivo(faseEventoArea, documento, tipoDocumento);
		
		try {
			saveOrUpdate(documentoClassificacao);
			
			if(tipoDocumento == TipoDocumento.CRITERIOS_AVALIACAO_QUALIS)
				gerarHistoricoCriteriosAvaliacao(faseEventoArea, documentoClassificacao.getIdDocumento(), "Arquivo anexado originalmente pelo coordenador de área durante o período de classificação.");
		} catch (DAOException e) {
			if(e.getCause().getClass().equals(ConstraintViolationException.class))
				throw new NegocioException("Este arquivo já foi anexado anteriormente. Por favor, selecione outro arquivo.");
			throw new DAOException(e);
		}
	}
	
	/**
	 * Responsável por cadastrar um novo documento vinculado a uma classificação.
	 * 
	 * @throws DAOException 
	 */
	public void cadastrarCriteriosAvaliacao(FaseEventoArea faseEventoArea, Arquivo documento, String motivoAlteracao, Long idDocumentoClassificacao, boolean publicar) throws NegocioException, Exception{
		DocumentoClassificacao documentoClassificacao = inserirArquivo(faseEventoArea, documento, TipoDocumento.CRITERIOS_AVALIACAO_QUALIS);
		
		gerarHistoricoCriteriosAvaliacao(faseEventoArea, documentoClassificacao.getIdDocumento(), motivoAlteracao);
		
		if(publicar)
			getGenericDao().updateField(DocumentoClassificacao.class, idDocumentoClassificacao, "idDocumento", documentoClassificacao.getIdDocumento());
	}
	
	/**
	 * Responsável por alterar um documento publicado de uma classificação.
	 * 
	 * @throws DAOException 
	 */
	public void alterarCriteriosAvaliacao(DocumentoClassificacao documentoClassificacao, List<HistoricoAlteracaoDocumentoClassificacao> historicos) throws NegocioException, Exception{
		HistoricoAlteracaoDocumentoClassificacao documentoSelecionado = new HistoricoAlteracaoDocumentoClassificacao();
		HistoricoAlteracaoDocumentoClassificacao ultimoDocumentoEnviado = new HistoricoAlteracaoDocumentoClassificacao();
		
		int i = 0;
		for(HistoricoAlteracaoDocumentoClassificacao h : historicos){
			if(i == 0)
				ultimoDocumentoEnviado = h;
			
			if(h.isSelecionado())
				documentoSelecionado = h;
			
			i++;
		}
		
		if(documentoSelecionado.isSelecionado() == documentoSelecionado.isPublicado() || documentoSelecionado.getIdDocumento() == documentoClassificacao.getIdDocumento())
			throw new NegocioException("Este documento já foi publicado anteriormente. Por favor, selecione outro documento.");
		
		if(!ultimoDocumentoEnviado.equals(documentoSelecionado))
			gerarHistoricoCriteriosAvaliacao(documentoSelecionado.getFaseEventoArea(), documentoSelecionado.getIdDocumento(), "Alteração para um documento já cadastrado anteriormente.");
		
		if(ValidatorUtil.isNotEmpty(documentoSelecionado))
			getGenericDao().updateField(DocumentoClassificacao.class, documentoClassificacao.getId(), "idDocumento", documentoSelecionado.getIdDocumento());
	}
	
	/**
	 * Responsável por gerar o histórico de alterações dos documentos dos critérios de avaliação de uma classificação.
	 * 
	 * @param faseEventoArea
	 * @param idDocumento
	 * @param motivoAlteracao
	 * @throws DAOException
	 */
	private void gerarHistoricoCriteriosAvaliacao(FaseEventoArea faseEventoArea, Long idDocumento, String motivoAlteracao) throws DAOException{
		HistoricoAlteracaoDocumentoClassificacao historico = new HistoricoAlteracaoDocumentoClassificacao();
		historico.setFaseEventoArea(faseEventoArea);
		historico.setIdDocumento(idDocumento);
		historico.setMotivo(motivoAlteracao);
		save(historico);
	}
	
	/**
	 * Responsável por recuperar um documento.
	 * 
	 * @param idArquivo
	 * @return
	 * @throws Exception
	 */
	private Arquivo getArquivo(long idArquivo) throws Exception{
		if(idArquivo == 0)
			return null;
		
		Map<String, Object> info = service.infoArquivo(idArquivo);
		
		if(info == null || info.isEmpty() || info.get("nome") == null)
			return null;
		
		Arquivo arquivo = new Arquivo(info);
		
		return arquivo;
	}
	
	/**
	 * Responsável por remover um documento vinculado a uma classificação de veículo.
	 * 
	 * @throws DAOException 
	 */
	public void remover(Arquivo documento) throws Exception{
		if(documento != null && !documento.isEmpty()){
			DocumentoClassificacao propostaDocumento = getGenericDao().findByExactField(DocumentoClassificacao.class, "idDocumento", documento.getId());
			remove(propostaDocumento);
		}
	}
	
}