package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.ConversationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Bean responsável por centralizar as ações referentes à Clientela de Avaliação
 * 
 * @author Taeko Elias
 *
 */
@Named
@ConversationScoped
public class ManutencaoClientelaAvaliacaoMBean extends SucupiraMBean<ContextoAvaliacao> {
	
	private static final String TRANSACAO_GERENCIAR = "gestaoCursosNovos_agendaClientelaAvaliacao_gerenciar";
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "gestaoCursosNovos_agendaClientelaAvaliacao_listarVisualizar";
	
	private static final String CADASTRO_INFO = "/avaliacao/agendaClientelaAvaliacao/formInfoAgendaClientelaAvaliacao";
	
	/** Responsável pelas operações de consulta referente a clientela */
	@Inject
	private ClientelaAvaliacaoMBean baseClientela;
	
	/** Lista as situações */
	private List<TipoSituacaoProposta> listaSituacoes;
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		
		obj = new ContextoAvaliacao();
		obj.inicializarDados();
		
		listaSituacoes = new ArrayList<TipoSituacaoProposta>();
		listaSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.EM_ANALISE_MERITO));
		listaSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO));
		listaSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.ANALISADA_MUDANCA_AREA_AVALIACAO));
		listaSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.PENDENTE_ANALISE_MERITO_APOS_DILIGENCIA));
		listaSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_CTC));
		listaSituacoes.add(new TipoSituacaoProposta(TipoSituacaoProposta.ANALISE_AREA_ESTORNADA));

		baseClientela.reset();
		baseClientela.setTipoAvaliacao(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		baseClientela.setTipoEtapa(new TipoEtapa(TipoEtapa.AVALIACAO));
		baseClientela.setFaseEtapa(new SubtipoEtapa(SubtipoEtapa.ANALISE));
		baseClientela.setTituloClientela("Agenda/Clientela de Avaliação");
	}
		
	public String iniciarConsulta() throws DAOException {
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
