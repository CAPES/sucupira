package br.gov.capes.sucupirabase.arquivos;

import java.util.Map;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.EntidadeComArquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
@Named
@ApplicationScoped
public class ArquivoSucupiraMBean extends AbstractMBean{
	
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/**
	 * Método responsável por retornar as informações referentes a um arquivo
	 * 
	 * @param idArquivo
	 * @param e
	 * @return
	 * @throws Exception
	 */
	public Map<String, Object> recuperaInformacoesArquivo(long idArquivo, EntidadeComArquivo e) throws Exception{
		Map<String, Object> info = arquivoMBean.recuperaInformacoesArquivo(idArquivo);
		
		if(info != null){
			e = getGenericDao().findByPrimaryKey(e.getClass(),e.getId());
			
			String descritor =  e.getDescritorArquivo();
			
			TipoDocumento tipo = getGenericDao().findByPrimaryKey(TipoDocumento.class, (Integer)info.get("tipo"));
			String nmTipo =  StringUtil.lowerCase(StringUtil.replace(tipo.getNome(), " ", "_"));
			
			descritor += "_"+ nmTipo +"_"+ (String)info.get("nome");
			info.put("desc", descritor);
			
			return info;
		}
		
		return null;
	}
	
	/**
	 * Método responsável por recuperar um arquivo associado a uma entidade
	 * 
	 * @param idArquivo
	 * @throws Exception
	 */
	public void recuperaArquivo(long idArquivo, EntidadeComArquivo e) throws Exception{
		arquivoMBean.recuperaArquivo(idArquivo, recuperaInformacoesArquivo(idArquivo,e));
	}
}