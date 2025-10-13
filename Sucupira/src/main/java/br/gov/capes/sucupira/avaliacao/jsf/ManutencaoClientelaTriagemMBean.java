package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Bean responsável por centralizar às ações referentes referentes a Clientela de Triagem
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class ManutencaoClientelaTriagemMBean extends SucupiraMBean<ContextoAvaliacao> {

	private static final String MSG_TITULO_CLIENTELA = "Agenda/Clientela de Triagem";
	
	/** Responsável pelas operações de consulta referente a clientela */
	@Inject
	private ClientelaAvaliacaoMBean baseClientela;
	
	/** Indica as situações de clientela */
	private List<TipoSituacaoProposta> listaSituacoes;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void reset(){
		obj = new ContextoAvaliacao();
		
		listaSituacoes = new ArrayList<TipoSituacaoProposta>();
		listaSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.EM_ANALISE_MERITO));
		
		baseClientela.reset();
		baseClientela.setTipoAvaliacao(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		baseClientela.setTipoEtapa(new TipoEtapa(TipoEtapa.TRIAGEM));
		baseClientela.setFaseEtapa(new SubtipoEtapa(SubtipoEtapa.ANALISE));
		baseClientela.setTituloClientela(MSG_TITULO_CLIENTELA);
	}

	public String iniciarConsulta() throws ArqException {

		reset();

		baseClientela.setSituacoes(listaSituacoes);
		baseClientela.iniciarConversacao();
		return redirect(baseClientela.consultar());
	}

	public String iniciarCadastro() throws Exception {
		reset();
		
		baseClientela.setSituacoes(listaSituacoes);
		baseClientela.iniciarConversacao();
		return redirect(baseClientela.iniciarCadastro());
	}
}
