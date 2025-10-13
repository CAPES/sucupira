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
 * Responsável por centralizar as ações referentes à Clientela de Reconsideração
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class ClientelaReconsideracaoMBean extends SucupiraMBean<ContextoAvaliacao> {
	
	private static final String TRANSACAO_GERENCIAR = "gestaoCursosNovos_agendaClientelaReconsideracao_gerenciar";
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "gestaoCursosNovos_agendaClientelaReconsideracao_visualizar";
	
	private static final String MSG_TITULO_CLIENTELA = "Agenda/Clientela de Reconsideração";
	
	/** Responsável pelas operações de consulta de clientela */
	@Inject
	private ClientelaAvaliacaoMBean baseClientela;
	
	/** Lista as situações */
	private List<TipoSituacaoProposta> listaSituacoes;
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		obj = new ContextoAvaliacao();
		
		listaSituacoes = new ArrayList<TipoSituacaoProposta>();
		listaSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA));
		listaSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_RECONSIDERACAO));
		listaSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.ANALISE_RECONSIDERACAO_ESTORNADA));
		
		baseClientela.reset();
		baseClientela.setTipoAvaliacao(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		baseClientela.setTipoEtapa(new TipoEtapa(TipoEtapa.RECONSIDERACAO));
		baseClientela.setFaseEtapa(new SubtipoEtapa(SubtipoEtapa.RECONSIDERACAO));
		baseClientela.setTituloClientela(MSG_TITULO_CLIENTELA);
	}
	
	public String iniciarConsulta() throws ArqException {
		checkTransacao(TRANSACAO_GERENCIAR,TRANSACAO_LISTAR_VISUALIZAR);
		
		reset();
		
		baseClientela.setSituacoes(listaSituacoes);
		baseClientela.iniciarConversacao();
		return redirect(baseClientela.consultar());
	}

	public String iniciarCadastro() throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		reset();
		
		baseClientela.setSituacoes(listaSituacoes);
		baseClientela.iniciarConversacao();
		return redirect(baseClientela.iniciarCadastro());
	}
}