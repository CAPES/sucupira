package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Responsável pela manutenção das clientela de homologação da avaliação de programas
 * 
 * @author taeko
 *
 */

@Named
@RequestScoped
public class ManutencaoClientelaHomologacaoProgramaMBean extends SucupiraMBean{

	private static final String TRANSACAO = "avaliacaoPrograma_clientelaHomologacao_gerenciar";
	
	/** Responsável pelas operações de consulta referente a clientela */
	@Inject
	private ClientelaAvaliacaoProgramaMBean baseClientela;

	private void reset(){
		
		baseClientela.reset();
		baseClientela.setTipoAvaliacao(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		baseClientela.setTipoEtapa(new TipoEtapa(TipoEtapa.HOMOLOGACAO_CTC));
		baseClientela.setFaseEtapa(new SubtipoEtapa(SubtipoEtapa.ANALISE));
		baseClientela.setSituacaoAvaliacaoPrograma(new ArrayList<TipoSituacaoAvaliacaoPrograma>());
		baseClientela.getSituacaoAvaliacaoPrograma().add(new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO));
		baseClientela.getSituacaoAvaliacaoPrograma().add(new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.ESTORNADA_HOMOLOGACAO_CTC));
		baseClientela.setTituloClientela("Agenda/Clientela de Homologação da Avaliação de Programas");
	}
	
	public String iniciarConsulta() throws DAOException {
		checkTransacao(TRANSACAO);
		
		reset();

		baseClientela.iniciarConversacao();
		return baseClientela.iniciarListagem();
	}

	public String iniciarCadastro() throws Exception{
		checkTransacao(TRANSACAO);
		
		reset();
		
		baseClientela.iniciarConversacao();
		return redirect(baseClientela.iniciarCadastro());
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}
}
