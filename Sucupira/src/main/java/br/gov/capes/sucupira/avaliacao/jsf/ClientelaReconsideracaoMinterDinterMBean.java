package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por centralizar as ações referentes à Clientela de Reconsideração do Minter/Dinter.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class ClientelaReconsideracaoMinterDinterMBean extends SucupiraMBean<ContextoAvaliacao> {
	
	private static final String TRANSACAO_GERENCIAR = "minterDinter_agendaClientelaReconsideracao_gerenciar";
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "minterDinter_agendaClientelaReconsideracao_visualizar";

	private static final String MSG_TITULO_CLIENTELA = "Agenda/Clientela de Reconsideração";
	
	private static final String MSG_TITULO_CLIENTELA_HOMOLOGACAO_RECONSIDERACAO = "Agenda/Clientela de Homologação de Reconsideração";
	
	@Inject
	private ConsultadorClientelaMinterDinterMBean consultador;
	
	/** Indica uma lista de situações referentes a clientela Minter/Dinter */
	private List<TipoSituacaoProjeto> listaSituacoes;
	
	private int tipoEtapa;
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		obj = new ContextoAvaliacao();
		obj.setEtapaAvaliacao(new EtapaAvaliacao());
		obj.setAreaAvaliacao(new AreaAvaliacao());
		obj.setModalidade(new ProgramaModalidade());
		
		listaSituacoes = new ArrayList<TipoSituacaoProjeto>();
		listaSituacoes.add(new TipoSituacaoProjeto (TipoSituacaoProjeto.ANALISADA_RECONSIDERACAO_PRO_REITORIA));
		listaSituacoes.add(new TipoSituacaoProjeto (TipoSituacaoProjeto.ANALISE_RECONSIDERACAO_ESTORNADA));
		
		consultador.reset();
		consultador.setTipoAvaliacao(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
		//09/07/24 - Setando o tipo da etapa.
		tipoEtapa = Integer.parseInt(getParameter("idTipoEtapa"));
		
		if(tipoEtapa == TipoEtapa.RECONSIDERACAO ) {  
			TipoEtapa tipoReconsideracao = new TipoEtapa();
			tipoReconsideracao.setId(TipoEtapa.RECONSIDERACAO);
			consultador.setTipoEtapa(tipoReconsideracao);
			consultador.setFaseEtapa(new SubtipoEtapa(SubtipoEtapa.RECONSIDERACAO));
			consultador.setTituloClientela(MSG_TITULO_CLIENTELA);
		}
		if(tipoEtapa == TipoEtapa.HOMOLOGACAO_RECONSIDERACAO ) { 
			TipoEtapa tipoHomologacaoReconsideracao = new TipoEtapa();
			tipoHomologacaoReconsideracao.setId(TipoEtapa.HOMOLOGACAO_RECONSIDERACAO);
			consultador.setTipoEtapa(tipoHomologacaoReconsideracao);
			consultador.setFaseEtapa(new SubtipoEtapa(SubtipoEtapa.RECONSIDERACAO));
			consultador.setTituloClientela(MSG_TITULO_CLIENTELA_HOMOLOGACAO_RECONSIDERACAO);
		}
		
		
	}
	
	public String iniciarConsulta() throws DAOException, NegocioException {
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

	public int getTipoEtapa() {
		return tipoEtapa;
	}

	public void setTipoEtapa(int tipoEtapa) {
		this.tipoEtapa = tipoEtapa;
	}
	
	
	
}