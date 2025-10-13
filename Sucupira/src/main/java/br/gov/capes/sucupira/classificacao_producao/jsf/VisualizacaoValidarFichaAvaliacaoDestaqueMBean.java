package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;

import javax.annotation.PostConstruct;

import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaqueArea;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@SucupiraScoped
public class VisualizacaoValidarFichaAvaliacaoDestaqueMBean extends SucupiraMBean<FichaAvaliacaoDestaqueArea> {

	private final static String TRANSACAO = "sucupira_validarFichaAvaliacaoDestaque_gerenciar";
	
	@PostConstruct
	public void init() {
		
		long idFicha = getParameterLong("ficha");
		long idFichaArea = getParameterLong("fichaArea");
		long idArea = getParameterLong("area");
		
		obj = new FichaAvaliacaoDestaqueArea();
		obj.setArea(getGenericDao().findByPrimaryKey(AreaAvaliacao.class, idArea));
		
		if (idFichaArea > 0) {
			carregarFichaArea(idFichaArea);
		} else {
			montarFichaArea(carregarFicha(idFicha));
		}
		
	}
	
	private void carregarFichaArea(long idFichaArea) {
		
		obj = getGenericDao().findByPrimaryKey(FichaAvaliacaoDestaqueArea.class, idFichaArea);
    	
		obj.setQuesitos(getGenericDao().findByField(QuesitoFichaDestaqueArea.class, "fichaDestaqueArea.id", obj.getId(), "ordem", "ASC"));
		obj.setPareceres(getGenericDao().findByField(ParecerFichaDestaqueArea.class, "fichaDestaqueArea.id", obj.getId(), "ordem", "ASC"));
    	for (QuesitoFichaDestaqueArea q : obj.getQuesitos()) {
    		q.setItens(getGenericDao().findByField(ItemFichaDestaqueArea.class, "quesitoArea.id", q.getId(), "ordem", "ASC"));
    		q.setPareceres(getGenericDao().findByField(ParecerFichaDestaqueArea.class, "quesitoDestaqueArea.id", q.getId(), "ordem", "ASC"));
    	}
		
	}
	
	private FichaAvaliacaoDestaque carregarFicha(long idFicha) {
		
		FichaAvaliacaoDestaque ficha = getGenericDao().findByPrimaryKey(FichaAvaliacaoDestaque.class, idFicha);
    	
		ficha.setQuesitos(getGenericDao().findByField(QuesitoFichaDestaque.class, "fichaDestaque.id", idFicha, "ordem", "ASC"));
		ficha.setPareceres(getGenericDao().findByField(ParecerFichaDestaque.class, "fichaDestaque.id", idFicha, "ordem", "ASC"));
    	for (QuesitoFichaDestaque q : ficha.getQuesitos()) {
    		q.setItens(getGenericDao().findByField(ItemFichaDestaque.class, "quesito.id", q.getId(), "ordem", "ASC"));
    		q.setPareceres(getGenericDao().findByField(ParecerFichaDestaque.class, "quesitoDestaque.id", q.getId(), "ordem", "ASC"));
    	}
    	
    	return ficha;
	}
	
	private void montarFichaArea(FichaAvaliacaoDestaque ficha) {
		
		obj.setQuesitos(new ArrayList<QuesitoFichaDestaqueArea>());
		obj.setPareceres(new ArrayList<ParecerFichaDestaqueArea>());
		obj.setFicha(ficha);
		
		for (QuesitoFichaDestaque quesito : ficha.getQuesitos()) {
			QuesitoFichaDestaqueArea quesitoArea = new QuesitoFichaDestaqueArea();
			quesitoArea.setOrdem(quesito.getOrdem());
			quesitoArea.setItens(new ArrayList<ItemFichaDestaqueArea>());
			quesitoArea.setPareceres(new ArrayList<ParecerFichaDestaqueArea>());
			
			for (ItemFichaDestaque item : quesito.getItens()) {
				ItemFichaDestaqueArea itemArea = new ItemFichaDestaqueArea();
				itemArea.setOrdem(item.getOrdem());
				itemArea.setTitulo(item.getTitulo());
				quesitoArea.getItens().add(itemArea);
			}
			
			for (ParecerFichaDestaque parecer : quesito.getPareceres()) {
				ParecerFichaDestaqueArea parecerArea = new ParecerFichaDestaqueArea();
				parecerArea.setOrdem(parecer.getOrdem());
				parecerArea.setDescricao(parecer.getDescricao());
				
				quesitoArea.getPareceres().add(parecerArea);
			}
			
			obj.getQuesitos().add(quesitoArea);
		}
		
		for (ParecerFichaDestaque parecer : ficha.getPareceres()){
			ParecerFichaDestaqueArea parecerArea = new ParecerFichaDestaqueArea();
			parecerArea.setOrdem(parecer.getOrdem());
			parecerArea.setDescricao(parecer.getDescricao());
			
			obj.getPareceres().add(parecerArea);
		}
	}
	
	public String getTituloBarraPareceres() {
		if (obj.getFicha().getEvento().getTipoEvento().isEventoIndicacaoEgresso())
			return "Pareceres para o egresso";
		else 
			return "Pareceres para a(o) produção/trabalho de conclusão";
	}
	
}
