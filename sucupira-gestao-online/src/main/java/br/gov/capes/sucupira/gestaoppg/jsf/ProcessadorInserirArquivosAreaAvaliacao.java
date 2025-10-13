package br.gov.capes.sucupira.gestaoppg.jsf;

import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.services.ServicoDocumento;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.DocumentosCoordenadorAreaAvaliacaoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentoCoordenadorAreaAvaliacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorInserirArquivosAreaAvaliacao extends ProcessadorSucupira {
	
	@Inject
	private EnvioArquivoService service;
	
	@Inject
	private DocumentosCoordenadorAreaAvaliacaoDao documentosAreaAvaliacaoDao;
	
	private String ids;
	
	@Inject
	private ServicoDocumento servicoDocumento;
	
	public String cadastrarDocumentos(List<br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto> arquivos, Long idAreaAvaliacao) throws DAOException, NegocioException, ServicoDocumentosException {
		validateCadastroAnexoDocumento(arquivos, idAreaAvaliacao);

		ids = "";
		for (br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto sd : arquivos) {
			if (ValidatorUtil.isEmpty(sd)) {
				long idDocumento = service.inserirArquivo(sd.getArquivo(),
						sd.getIdPessoa(),
						sd.getNomePessoa(),
						sd.getIdTipoDoc());
				
				ids += ids.isEmpty() ? sd.getArquivo().getNome() + ": " + idDocumento : "\r\n" + sd.getArquivo().getNome() + ": " +idDocumento;

			}
		}
		
		return ids;
	}

	public void validateCadastroDocumentoAreaAvaliacao(DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao) throws ServicoDocumentosException, NegocioException {
		if (documentoCoordenadorAreaAvaliacao == null) {
			throw new NegocioException("documentoCoordenadorAreaAvaliacao não pode ser nulo.");
		}

		if(ValidatorUtil.isEmpty(documentoCoordenadorAreaAvaliacao.getAnoDocumento())) {
			throw new NegocioException("Ano documento: campo deve ser de preenchimento obrigatório.");

		}
		if(ValidatorUtil.isEmpty(documentoCoordenadorAreaAvaliacao.getDsAssuntoDocumento())) {
			throw new NegocioException("Assunto documento: campo deve ser de preenchimento obrigatório.");
		}
		if(ValidatorUtil.isEmpty(documentoCoordenadorAreaAvaliacao.getDsPalavrachave())) {
			throw new NegocioException("Palavra chave: campo deve ser de preenchimento obrigatório.");
		}
	}

	public void validateCadastroAnexoDocumento(List<ArquivoDto> anexos, Long idAreaAvaliacao) throws ServicoDocumentosException, NegocioException {
		if (ValidatorUtil.isEmpty(anexos)){
			throw new NegocioException("É necessário indicar um arquivo a ser anexado.");
		}

		if (anexos.size() > 1) {
			throw new NegocioException("Não é possivel anexar mais de um arquivo.");
		}

		if (possuiArquivoDuplicado(anexos, idAreaAvaliacao)) {
			throw new NegocioException("Este arquivo já foi anexado anteriormente");
		}

		for (ArquivoDto anexo : anexos) {
			if (anexo.getArquivo() != null && anexo.getArquivo().getNome() != null && anexo.getArquivo().getNome().toLowerCase().contains(".exe".toLowerCase())) {
				throw new NegocioException("Extensão de arquivo inválido.");
			}
		}
	}

	/**
	 * Método responsável por retornar um documento vinculado à proposta
	 *
	 * @param idArquivo
	 * @return
	 * @throws Exception
	 */
	public Arquivo getArquivo(long idArquivo) throws Exception{
		if(idArquivo == 0)
			return null;
		
		Map<String, Object> info = service.infoArquivo(idArquivo);
		
		if(info == null || info.isEmpty() || info.get("nome") == null)
			return null;
		
		Arquivo arquivo = new Arquivo(info);
		
		return arquivo;
	}
	
	public Map<String, Object> recuperarDocumentoCoordenadorAreaAvaliacao(long idDocumento) throws ServicoDocumentosException {
		
		 Map<String, Object> teste = service.infoArquivo(idDocumento);
		
		 return teste;
	}
	
	public InputStream recuperarArquivoServico(long idArquivo) throws ServicoDocumentosException {
		
		return service.recuperaArquivo(idArquivo);
	}
	
	public List<DocumentoCoordenadorAreaAvaliacao> listaDocumentosCoordenadorAreaAvaliacao(
			long idAreaAvaliacao,
			Integer anoDocumento,
			String assuntoDocumento,
			String palavraChave,
			Date dataInicio,
			Date dataFim,
			PaginacaoListagem paginacao
	) {
		List<DocumentoCoordenadorAreaAvaliacao> lista = documentosAreaAvaliacaoDao
				.findAllDocumentosCoordAreaAvaliacao(idAreaAvaliacao,anoDocumento, dataInicio, dataFim, assuntoDocumento, palavraChave, paginacao);
		
		return lista;
	}
	
	
	public void servicoExcluirArquivo(long id) throws ServicoDocumentosException {
		
		servicoDocumento.removeArquivo(id);
	}
	
	public Arquivo recuperarInfoArquivo(long idDocumento) throws ServicoDocumentosException {
		Arquivo arquivo = null;
		try {
			Map<String, Object> inputFile = servicoDocumento.infoArquivo(idDocumento); 
			arquivo = new Arquivo(inputFile);
			
		} catch (Exception e) {
			// TODO: handle exception
		}

		return arquivo;
	}

	/**
	 * Metodo responsável por cadastrar um novo documento na tabela do ppg avaliação.
	 *
	 * */
	public void salvarDocumentoAreaAvaliacao(DocumentoCoordenadorAreaAvaliacao documentoAreaAvaliacao) throws DAOException, NegocioException, ServicoDocumentosException {
		validateCadastroDocumentoAreaAvaliacao(documentoAreaAvaliacao);
		getGenericDao().save(documentoAreaAvaliacao);
	}

	/**
	 * Metodo responsável por atualizar um novo documento na tabela do ppg avaliação.
	 *
	 * */
	public void atualizarDocumentoAreaAvaliacao(DocumentoCoordenadorAreaAvaliacao documentoAreaAvaliacao) throws DAOException, NegocioException, ServicoDocumentosException {
		validateCadastroDocumentoAreaAvaliacao(documentoAreaAvaliacao);
		getGenericDao().update(documentoAreaAvaliacao);
	}

	public boolean possuiArquivoDuplicado(List<ArquivoDto> anexos, Long idAreaAvaliacao) throws ServicoDocumentosException {

		List<DocumentoCoordenadorAreaAvaliacao>  lista = this.listaDocumentosCoordenadorAreaAvaliacao(idAreaAvaliacao, 0,"","", null, null, null);
		for (DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao : lista) {
			Arquivo arquivo = this.recuperarInfoArquivo(documentoCoordenadorAreaAvaliacao.getIdDocumento());
			for (ArquivoDto novoAnexo : anexos) {
				return (novoAnexo.getId() == 0 || !Objects.equals(novoAnexo.getId(), arquivo.getId())) && arquivo.getNome().equals(novoAnexo.getArquivo().getNome());
			}
		}
		return false;
	}

	public EnvioArquivoService getService() {
		return service;
	}

	public void setService(EnvioArquivoService service) {
		this.service = service;
	}

	public DocumentosCoordenadorAreaAvaliacaoDao getDocumentosAreaAvaliacaoDao() {
		return documentosAreaAvaliacaoDao;
	}

	public void setDocumentosAreaAvaliacaoDao(DocumentosCoordenadorAreaAvaliacaoDao documentosAreaAvaliacaoDao) {
		this.documentosAreaAvaliacaoDao = documentosAreaAvaliacaoDao;
	}

	public ServicoDocumento getServicoDocumento() {
		return servicoDocumento;
	}

	public void setServicoDocumento(ServicoDocumento servicoDocumento) {
		this.servicoDocumento = servicoDocumento;
	}
}
