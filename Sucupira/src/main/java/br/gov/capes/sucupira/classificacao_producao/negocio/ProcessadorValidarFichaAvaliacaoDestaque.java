package br.gov.capes.sucupira.classificacao_producao.negocio;

import java.util.ArrayList;

import javax.ejb.Stateless;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaqueArea;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorValidarFichaAvaliacaoDestaque extends ProcessadorSucupira {

	public void cadastrar(FichaAvaliacaoDestaque ficha, long idArea) throws DAOException {
		
		FichaAvaliacaoDestaqueArea fichaArea = montarFichaArea(ficha, idArea);
		
		salvarFicha(fichaArea);
		
	}
	
	private FichaAvaliacaoDestaqueArea montarFichaArea(FichaAvaliacaoDestaque ficha, long idArea) {
		
		FichaAvaliacaoDestaqueArea fichaArea = new FichaAvaliacaoDestaqueArea();
		
		fichaArea.setArea(new AreaAvaliacao(idArea));
		fichaArea.setQuesitos(new ArrayList<QuesitoFichaDestaqueArea>());
		fichaArea.setPareceres(new ArrayList<ParecerFichaDestaqueArea>());
		fichaArea.setFicha(ficha);
		
		for (QuesitoFichaDestaque quesito : ficha.getQuesitos()) {
			QuesitoFichaDestaqueArea quesitoArea = new QuesitoFichaDestaqueArea();
			quesitoArea.setFichaDestaqueArea(fichaArea);
			quesitoArea.setOrdem(quesito.getOrdem());
			quesitoArea.setNome(quesito.getNome());
			quesitoArea.setExibeJustificativa(quesito.isExibeJustificativa());
			quesitoArea.setExibeParecer(quesito.isExibeParecer());
			if (quesito.getId() > 0)
				quesitoArea.setQuesito(quesito);
			quesitoArea.setItens(new ArrayList<ItemFichaDestaqueArea>());
			quesitoArea.setPareceres(new ArrayList<ParecerFichaDestaqueArea>());
			
			for (ItemFichaDestaque item : quesito.getItens()) {
				ItemFichaDestaqueArea itemArea = new ItemFichaDestaqueArea();
				itemArea.setOrdem(item.getOrdem());
				itemArea.setQuesitoArea(quesitoArea);
				itemArea.setTitulo(item.getTitulo());
				if (item.getId() > 0)
					itemArea.setItemDestaque(item);
				quesitoArea.getItens().add(itemArea);
			}
			
			for (ParecerFichaDestaque parecer : quesito.getPareceres()) {
				ParecerFichaDestaqueArea parecerArea = new ParecerFichaDestaqueArea();
				parecerArea.setOrdem(parecer.getOrdem());
				parecerArea.setDescricao(parecer.getDescricao());
				parecerArea.setQuesitoDestaqueArea(quesitoArea);
				if (parecer.getId() > 0)
					parecerArea.setParecerFichaDestaque(parecer);
				
				quesitoArea.getPareceres().add(parecerArea);
			}
			
			fichaArea.getQuesitos().add(quesitoArea);
		}
		
		for (ParecerFichaDestaque parecer : ficha.getPareceres()){
			ParecerFichaDestaqueArea parecerArea = new ParecerFichaDestaqueArea();
			parecerArea.setOrdem(parecer.getOrdem());
			parecerArea.setDescricao(parecer.getDescricao());
			parecerArea.setFichaDestaqueArea(fichaArea);
			
			fichaArea.getPareceres().add(parecerArea);
		}
		
		return fichaArea;
	}
	
	private void salvarFicha(FichaAvaliacaoDestaqueArea fichaArea) throws DAOException {
		saveOrUpdate(fichaArea);
		
		for (QuesitoFichaDestaqueArea quesito : fichaArea.getQuesitos()) {
			
			saveOrUpdate(quesito);
			for (ParecerFichaDestaqueArea parecer : quesito.getPareceres()) {
				parecer.setId(0);
				saveOrUpdate(parecer);
			}
				
			for (ItemFichaDestaqueArea item : quesito.getItens()) {
				item.setId(0);
				saveOrUpdate(item);
			}
		}		
		
		for (ParecerFichaDestaqueArea parecer : fichaArea.getPareceres()) {
			saveOrUpdate(parecer);
		}
	}
	
}
