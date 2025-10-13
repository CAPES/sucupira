package br.gov.capes.sucupira.classificacao_producao.jsf;

import javax.annotation.PostConstruct;
import javax.inject.Inject;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaque;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@SucupiraScoped
public class VisualizarFichaAvaliacaoDestaqueMBean extends SucupiraMBean<FichaAvaliacaoDestaque> {

	private final static String TRANSACAO = "sucupira_manterFichaAvaliacaoDestaque_gerenciar";
	
	@Inject
	private ArquivoMBean arquivoMBean;
	
	@PostConstruct
	public void init() throws ServicoDocumentosException {
		
		checkTransacao(TRANSACAO);
		
		long idFicha = getParameterLong("ficha");
		obj = getGenericDao().findByPrimaryKey(FichaAvaliacaoDestaque.class, idFicha);
    	
    	if (obj.getIdDocumento() != null && obj.getIdDocumento() > 0)
    		obj.setArquivo(arquivoMBean.getArquivo(obj.getIdDocumento()));
    	    	
    	obj.setQuesitos(getGenericDao().findByField(QuesitoFichaDestaque.class, "fichaDestaque.id", idFicha, "ordem", "ASC"));
    	obj.setPareceres(getGenericDao().findByField(ParecerFichaDestaque.class, "fichaDestaque.id", idFicha, "ordem", "ASC"));
    	for (QuesitoFichaDestaque q : obj.getQuesitos()) {
    		q.setItens(getGenericDao().findByField(ItemFichaDestaque.class, "quesito.id", q.getId(), "ordem", "ASC"));
    		q.setPareceres(getGenericDao().findByField(ParecerFichaDestaque.class, "quesitoDestaque.id", q.getId(), "ordem", "ASC"));
    	}
		
	}
	
	public String getTituloBarraPareceres() {
		if (obj.getEvento().getTipoEvento().isEventoIndicacaoEgresso())
			return "Pareceres para o egresso";
		else 
			return "Pareceres para a(o) produção/trabalho de conclusão";
	}
	
}
