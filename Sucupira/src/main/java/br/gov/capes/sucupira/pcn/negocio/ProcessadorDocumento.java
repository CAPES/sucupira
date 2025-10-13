package br.gov.capes.sucupira.pcn.negocio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.pcn.dao.PropostaDocumentoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocumento;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve os 
 * documentos vinculados à proposta
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorDocumento extends ProcessadorSucupira{
	
	/** Responsável pela inserção, remoção e recuperação de arquivos do banco de dados*/
	@Inject
	private EnvioArquivoService service;
	
	@Inject
	private PropostaDocumentoDao propDocumentodao;
	
	/**
	 * Responsável por cadastrar um documento vinculado à proposta
	 * 
	 * @throws DAOException 
	 */
	public void cadastrar(PropostaPrograma proposta, Arquivo documento, long tipoDocumento) throws NegocioException, Exception{
		PropostaDocumento propostaDocumento = new PropostaDocumento();
		
		String mensagemErroTipoDoc = "Não é possível realizar o upload do arquivo, pois o mesmo " +
				   "já se encontra associado a outro tipo de documento na base de dados.";
		
		List<Map<String, Object>> bkpAntigos = new ArrayList<Map<String, Object>>();
		
		for(PropostaDocumento prop: proposta.getDocumentos()){
			bkpAntigos.add(service.infoArquivo(prop.getIdDocumento()));
		}
		
		long idDocumento = service.inserirArquivo(documento,proposta.getPessoa().getId(),proposta.getPessoa().getNmPessoa(),tipoDocumento);
		
		if(propDocumentodao.findUniquePropostaDocumento(idDocumento, proposta.getId())) {
			for (Map<String, Object> propDocumento : bkpAntigos) {
				Integer bkpTipo = (Integer) propDocumento.get("tipo");
				Integer bkpId = (Integer) propDocumento.get("id");
				if(Long.valueOf(bkpId)==idDocumento)
					service.inserirArquivo(documento,proposta.getPessoa().getId(),proposta.getPessoa().getNmPessoa(), Long.valueOf(bkpTipo));
			}
			throw new NegocioException(mensagemErroTipoDoc);
		}
		
		documento.setId(idDocumento);
		
		propostaDocumento.setProposta(proposta);
		propostaDocumento.setIdDocumento(idDocumento);
		
		saveOrUpdate(propostaDocumento);
		
		proposta.getDocumentos().add(propostaDocumento);
	}
	
	/**
	 * Método responsável por retornar um documento vinculado à proposta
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
	 * Responsável por remover um documento vinculado à proposta
	 * 
	 * @throws DAOException 
	 */
	public void remover(PropostaPrograma proposta, Arquivo documento) throws Exception{
		if(documento != null && !documento.isEmpty()){
			PropostaDocumento propostaDocumento = getGenericDao().findByExactField(PropostaDocumento.class, "idDocumento", documento.getId());
			remove(propostaDocumento);
			
			proposta.getDocumentos().remove(propostaDocumento);
		}
	}
}
