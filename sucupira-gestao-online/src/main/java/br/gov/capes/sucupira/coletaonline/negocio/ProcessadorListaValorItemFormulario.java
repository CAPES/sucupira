/*package br.gov.capes.sucupira.coletaonline.negocio;

import java.util.Date;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dao.ListaValorItemFormularioDao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.negocio.ProcessadorCadastro;
*//**
 * 
 * @author Jusabe Samuel
 *
 *//*
@Stateless
public class ProcessadorListaValorItemFormulario extends ProcessadorCadastro{
	@Inject
	ListaValorItemFormularioDao dao; 
	
	public void salvar(ListaValorItemFormulario obj) throws DAOException, NegocioException {
		ListaValorItemFormulario fromBanco = dao.findByNome(obj.getNome());
		if(fromBanco.getId() != obj.getId())
			throw new NegocioException(MensagensArquitetura.CAMPO_JA_INFORMADO, "Item de Formulário");
		
		obj.setClasse(null);
		obj.setDataInicio(new Date());

		TipoDadoItemFormulario tdif = new TipoDadoItemFormulario();
		tdif.setId(TipoDadoItemFormulario.COMBO);
		obj.setTipoDado(tdif);
		
		save(obj);
		for(ListaValorItem lvi : obj.getListaValorItens()){
			lvi.setListaValorItemFormulario(obj);
			save(lvi);
		}
	}
	
	public void alterar(ListaValorItemFormulario obj, List<ListaValorItem> itensRemovidos) throws DAOException, NegocioException {
		ListaValorItemFormulario fromBanco = dao.findByNome(obj.getNome());
		if(fromBanco.getId() != obj.getId())
			throw new NegocioException(MensagensArquitetura.CAMPO_JA_INFORMADO, "Item de Formulário");
		
		update(obj);
		for(ListaValorItem lvi : obj.getListaValorItens()){
			if(lvi.getId() == 0){
				lvi.setListaValorItemFormulario(obj);
				save(lvi);
			}
		}
		for(ListaValorItem lvi : itensRemovidos){
			remove(lvi);
		}
		
	}
	
	public void ativarDesativar(ListaValorItemFormulario obj) throws DAOException{
		update(obj);
	}
}
*/