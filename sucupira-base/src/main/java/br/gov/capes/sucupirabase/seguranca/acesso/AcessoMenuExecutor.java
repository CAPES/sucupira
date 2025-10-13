package br.gov.capes.sucupirabase.seguranca.acesso;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.seguranca.cliente.SegurancaService;
import br.gov.capes.arq.seguranca.cliente.ServicoAutenticacao;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

/**
 * Chain of Responsibility para executar o processamento de permissões
 * dos AcessoMenu em cadeias sequenciais.
 * 
 * @author Mário Melo
 *
 */
public abstract class AcessoMenuExecutor extends AbstractSucupiraMBean {

	private AcessoMenuExecutor next;

	public void executar(DadosAcesso dados) throws ArqException {
		processar(dados);
		if (next != null)
			next.executar(dados);
	}
	
	public abstract void processar(DadosAcesso dados) throws ArqException;
	
	public AcessoMenuExecutor getNext() {
		return next;
	}
	
	/**
	 * Apresenta o menu de acesso
	 * 
	 * @param classNext
	 * @return
	 * @throws ArqException
	 */
	public AcessoMenuExecutor setNext(Class< ? extends AcessoMenuExecutor> classNext) throws ArqException{
		try {
			this.next = BeanUtil.getBean(classNext);
			return next;
		} catch (Exception e) {
			throw new ArqException(e);
		} 
		
	}
	
	public Grupo getConfiguracaoGrupo(long idGrupo) throws ArqException{
		try{
			ServicoAutenticacao servico = getDao(ServicoAutenticacao.class);
			SegurancaService segurancaService = servico.getService();
			Grupo grupo = segurancaService.configuracaoGrupo(idGrupo);
			return grupo;
		}catch(Exception e){
    		throw new ArqException(e);
		}
	}
	public Grupo getConfiguracaoGrupo(long[] idsGrupos) throws ArqException{
		try{
			ServicoAutenticacao servico = getDao(ServicoAutenticacao.class);
			SegurancaService segurancaService = servico.getService();
			Grupo grupo = null;
			for (int i = 0; i < idsGrupos.length; i++) {
				try{
					grupo = segurancaService.configuracaoGrupo(idsGrupos[i]);
				}catch(Exception e){
		    		continue;
				}
				if(grupo!=null)
					break;
			}
			
			return grupo;
		}catch(Exception e){
    		throw new ArqException(e);
		}
	}
}
