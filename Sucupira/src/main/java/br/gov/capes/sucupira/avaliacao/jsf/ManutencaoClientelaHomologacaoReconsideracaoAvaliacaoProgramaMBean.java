package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;

/**
 * Implementação concreta do caso de uso "Agenda/Clientela de Homologação da Reconsideração",
 * baseado no {@link AbstractClientelaAvaliacaoProgramaMBean}
 * @author Jusabe Samuel
 */
@Named
@RequestScoped
public class ManutencaoClientelaHomologacaoReconsideracaoAvaliacaoProgramaMBean extends AbstractClientelaAvaliacaoProgramaMBean{

	@Override
	protected void reset() {
		baseClientela.reset();
		baseClientela.setTipoAvaliacao(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		baseClientela.setTipoEtapa(new TipoEtapa(TipoEtapa.HOMOLOGACAO_CTC));
		baseClientela.setFaseEtapa(new SubtipoEtapa(SubtipoEtapa.RECONSIDERACAO));
		baseClientela.setSituacaoAvaliacaoPrograma(new ArrayList<TipoSituacaoAvaliacaoPrograma>());
		baseClientela.getSituacaoAvaliacaoPrograma().add(new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.ANALISADO_PELA_AREA_AVALIACAO_RECONSIDERACAO));
		baseClientela.getSituacaoAvaliacaoPrograma().add(new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.ESTORNADA_HOMOLOGACAO_CTC_RECONSIDERACAO));
		baseClientela.setTituloClientela("Agenda/Clientela de Homologação da Reconsideração");	
	}

	@Override
	protected String transacao() {
		return "avaliacaoPrograma_clientelaReconsideracaoCTC_gerenciar";
	}
	
}
