package br.gov.capes.sucupirabase.jsf;

import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.CoordenacaoArea;

/**
 * Responsável por alterar as áreas de avaliação de um coordenador de área que possua várias
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PortalCoordenadorAreaMBean extends SucupiraMBean<CoordenacaoArea>{
	
	private AreaAvaliacao area;
	
	/**
	 * Construtor padrão
	 */
	public PortalCoordenadorAreaMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		area = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
	}
	
	/**
	 * Indica se o usuário é coordenador de mais de uma área de avaliação
	 * 
	 * @return
	 */
	public boolean isPossuiVariasAreas(){
		return  getDadosAcesso() != null && getDadosAcesso().isCoordenadorArea() && 
				!ValidatorUtil.isEmpty(getUsuarioLogado()) && 
				getUsuarioLogado().getCoordenadorArea() != null && 
				getUsuarioLogado().getCoordenadorArea().getAreas().size() > 1;
	}
	
	/**
	 * Responsável por selecionar uma área de avaliação no qual o usuário é coordenador
	 * 
	 * @throws DAOException
	 */
	public void selecionaAreaAvaliacao(ValueChangeEvent e) throws DAOException{
		long idAreaAvaliacao = (Long)e.getNewValue();
		area = getGenericDao().findByPrimaryKey(AreaAvaliacao.class, idAreaAvaliacao);
		getUsuarioLogado().getCoordenadorArea().setAreaAvaliacao(area);
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação que o usuário coordena
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getAreasAvaliacao() throws Exception{
		return toSelectItens(getUsuarioLogado().getCoordenadorArea().getAreas(), "id", "nome");
	}

	public AreaAvaliacao getArea(){
		return area;
	}

	public void setArea(AreaAvaliacao area){
		this.area = area;
	}
	
}