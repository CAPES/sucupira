package br.gov.capes.sucupira.lattes.negocio;

import java.util.HashMap;

import javax.ejb.Asynchronous;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorLattesAsync extends ProcessadorSucupira{
	
	@Inject
    private BoundSessionContext sessionContext;
	
	@EJB
	private ProcessadorSincronizacaoCurriculoLattes processadorCurriculoLattes;
	
	@Asynchronous
	public void cadastrar(Pessoa pessoa){
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		try {
			sessionContext.associate(map);
			sessionContext.activate();
			
			PacoteAtualizacaoLattes pacote = new PacoteAtualizacaoLattes();
			pacote.setUsuario(getUsuario());
			pacote.setEmailErro(ParametroHelper.getInstance().getParametro(ParametrosGerais.EMAIL_ERRO));
			
			processadorCurriculoLattes.atualizarCurriculo(pessoa, pacote, false);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			sessionContext.invalidate();
			sessionContext.deactivate();
			sessionContext.dissociate(map);
		}
	}
	
	private UsuarioSucupira getUsuario(){
		UsuarioSucupira usuario = new UsuarioSucupira();
		usuario.setLogin("DOCENTE_LATTES_WEBSUCUPIRA");
		return usuario;
	}
	
}