package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;

/**
 * Implementação concreta do caso de uso "Agenda/Clientela de Reconsideração da Avaliação de Programas",
 * baseado no {@link AbstractClientelaAvaliacaoProgramaMBean}
 * @author Jusabe Samuel
 */
@Named
@RequestScoped
public class ManutencaoClientelaReconsideracaoAvaliacaoProgramaMBean extends AbstractClientelaAvaliacaoProgramaMBean{

	@Override
	protected void reset() {
		baseClientela.reset();
		baseClientela.setTipoAvaliacao(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		baseClientela.setTipoEtapa(new TipoEtapa(TipoEtapa.RECONSIDERACAO));
		baseClientela.setFaseEtapa(new SubtipoEtapa(SubtipoEtapa.RECONSIDERACAO));
		baseClientela.setSituacaoAvaliacaoPrograma(new ArrayList<TipoSituacaoAvaliacaoPrograma>());
		baseClientela.getSituacaoAvaliacaoPrograma().add(new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA));
		baseClientela.getSituacaoAvaliacaoPrograma().add(new TipoSituacaoAvaliacaoPrograma(TipoSituacaoAvaliacaoPrograma.ESTORNADA_AVALIACAO_AREA_RECONSIDERACAO));
		baseClientela.setTituloClientela("Agenda/Clientela de Reconsideração da Avaliação de Programas");
	}

	@Override
	protected String transacao() {
		return "avaliacaoPrograma_clientelaReconsideracao_gerenciar";
	}

}
