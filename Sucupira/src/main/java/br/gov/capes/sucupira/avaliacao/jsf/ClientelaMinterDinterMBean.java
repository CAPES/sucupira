package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolve a clientela de minter/dinter
 *
 * @author Thalisson Muriel
 *
 */

@Named
@SessionScoped
public class ClientelaMinterDinterMBean extends SucupiraMBean<ContextoAvaliacao> {
	
	private static final String TRANSACAO_GERENCIAR = "minterDinter_agendaClientelaAvaliacao_gerenciar";
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "minterDinter_agendaClientelaAvaliacao_listarVisualizar";
	
	private static final String MSG_TITULO_CLIENTELA = "Agenda/Clientela de Avaliação";
	
	/** Responsável pelas operações que envolvem o consultador de clientela Minter/Dinter */
	@Inject
	private ConsultadorClientelaMinterDinterMBean consultador;
	
	/** Indica uma lista de situações referentes a clientela Minter/Dinter */
	private List<TipoSituacaoProjeto> listaSituacoes;
	
	/**
	 * Construtor padrão
	 */
	public ClientelaMinterDinterMBean(){
		
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		obj = new ContextoAvaliacao();
		
		listaSituacoes = new ArrayList<TipoSituacaoProjeto>();
		listaSituacoes.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.VALIDADO_TECNICAMENTE));
		listaSituacoes.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.VALIDADO_TECNICAMENTE_PENDENCIAS));
		listaSituacoes.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.ANALISE_AREA_ESTORNADA));
		
		consultador.reset();
		consultador.setTipoAvaliacao(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
		consultador.setTipoEtapa(new TipoEtapa(TipoEtapa.AVALIACAO));
		consultador.setFaseEtapa(new SubtipoEtapa(SubtipoEtapa.ANALISE));
		consultador.setTituloClientela(MSG_TITULO_CLIENTELA);
	}
	
	public String iniciarConsulta() throws DAOException {
		checkTransacao(TRANSACAO_GERENCIAR,TRANSACAO_LISTAR_VISUALIZAR);
		
		reset();
		
		consultador.setSituacoes(listaSituacoes);
		consultador.iniciarConversacao();
		return redirect(consultador.consultar());
	}

	public String iniciarCadastro() throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		reset();
		
		consultador.setSituacoes(listaSituacoes);
		consultador.iniciarConversacao();
		return redirect(consultador.iniciarCadastro());
	}
	
}