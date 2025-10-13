package br.gov.capes.sucupira.avaliacao.analise_ficha.negocio;

import java.io.File;
import java.io.InputStream;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.davi.DaviService;
import br.gov.capes.davi.modelo.BaseConhecimento;
import br.gov.capes.davi.modelo.BaseConhecimentoDocumento;

@Stateless
public class ProcessadorBaseConhecimento {

	private static final Logger LOGGER = LoggerFactory.getLogger(ProcessadorBaseConhecimento.class);
	
	@Inject
	private DaviService service;
	
	public List<BaseConhecimento> getall() throws NegocioException {
		LOGGER.debug("Recuperando as base de conhecimento");
		return service.getAllBaseConhecimento();
	}
	
	public List<BaseConhecimentoDocumento> getArquivos(BaseConhecimento base) throws NegocioException {
		LOGGER.debug("Recuperando arquivos da base de conhecimento");
		return service.getArquivosBaseConhecimento(base.getId());
	}
	
	public InputStream getDadosArquivo(BaseConhecimento base, BaseConhecimentoDocumento arquivo) throws NegocioException {
		LOGGER.debug("Recuperando dados do arquivo da base de conhecimento");
		return service.getDadosArquivos(base.getId(), arquivo.getDocumentoId());
	}
	
	public void remove(BaseConhecimento base, Long documentoId) throws NegocioException {
		LOGGER.debug("Remove arquivo da base de conhecimento");
		service.deleteArquivosBaseConhecimento(base.getId(),documentoId);
	}
	
	public void adiciona(BaseConhecimento base, Long tipoDocumentoId, File arquivo) throws NegocioException {
		LOGGER.debug("Adiciona arquivo na base de conhecimento");
		service.addArquivosBaseConhecimento(base.getId(), tipoDocumentoId, arquivo);
	}
}
