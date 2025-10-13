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
 * Bean responsável por centralizar às ações referentes a homologação
 * da Clientela de Avaliação
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class ManutencaoClientelaHomologacaoAvaliacaoMBean extends SucupiraMBean<ContextoAvaliacao>{

	private static final String TRANSACAO_GERENCIAR = "gestaoCursosNovos_agendaClientelaCTC_gerenciar";
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "gestaoCursosNovos_agendaClientelaCTC_visualizar";
	
	private static final String MSG_TITULO_CLIENTELA = "Agenda/Clientela de Homologação do CTC";
	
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
		listaSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO));
		listaSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_CTC));
		listaSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.ANALISE_CTC_ESTORNADA));

		baseClientela.reset();
		baseClientela.setTipoAvaliacao(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		baseClientela.setTipoEtapa(new TipoEtapa(TipoEtapa.HOMOLOGACAO_CTC));
		baseClientela.setFaseEtapa(new SubtipoEtapa(SubtipoEtapa.ANALISE));
		baseClientela.setTituloClientela(MSG_TITULO_CLIENTELA);
	}
	
	public String iniciarConsulta() throws ArqException {
		checkTransacao(TRANSACAO_GERENCIAR,TRANSACAO_LISTAR_VISUALIZAR);
		
		reset();

		baseClientela.setSituacoes(listaSituacoes);
		baseClientela.iniciarConversacao();
		return redirect(baseClientela.consultar());
	}

	public String iniciarCadastro() throws Exception {
		checkTransacao(TRANSACAO_GERENCIAR);
		
		reset();
		
		baseClientela.setSituacoes(listaSituacoes);
		baseClientela.iniciarConversacao();
		return redirect(baseClientela.iniciarCadastro());
	}
	
}