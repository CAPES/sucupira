package br.gov.capes.sucupira.publico.jsf.visualizarDestaques;

import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;

import br.gov.capes.arq.jsf.context.SucupiraScoped;

@SucupiraScoped
public class VisualizarDestaquesMBean {
	
	private static final String LISTAGEM = "/classificacao_producao/visualizar_destaque_area/listagem-destaques.xhtml";		
	
	@Inject
	private VisualizarDestaquesDao dao;
	
	private List<VisualizarDestaquesDto> producoes;
	
	private VisualizarDestaquesDto indicacao;
	
	@PostConstruct
	public String init() { 
		producoes = dao.findProducoesById();
		
		return LISTAGEM + "?faces-redirect=true";
	}
	
	public void viewIndicacao() {
		
		HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance()
				.getExternalContext().getRequest();
		
		String idProducaoRelevante = request.getParameter("idProducaoRelevante");
		
		indicacao = dao.findIndicacaoById(Long.parseLong(idProducaoRelevante));
	}

	public List<VisualizarDestaquesDto> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<VisualizarDestaquesDto> producoes) {
		this.producoes = producoes;
	}

	public VisualizarDestaquesDto getIndicacao() {
		return indicacao;
	}

	public void setIndicacao(VisualizarDestaquesDto indicacao) {
		this.indicacao = indicacao;
	}

}
