package br.gov.capes.sucupira.classificacao_producao.dominio;

import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Entity
@Table(name="INDICACAO_DESTAQUE_DOCUMENTO",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class IndicacaoDestaqueDocenteDocumento extends AbstractIndicacaoDestaqueDocumento<IndicacaoDestaqueDocente>{

	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_INDICACAO_DESTAQUE_PRODUCAO", nullable = false)
	private IndicacaoDestaqueDocente indicacaoDestaqueProducao;

	@Override
	public IndicacaoDestaqueDocente getIndicacaoDestaqueProducao() {
		return indicacaoDestaqueProducao;
	}

	@Override
	public void setIndicacaoDestaqueProducao(IndicacaoDestaqueDocente indicacaoDestaqueProducao) {
		this.indicacaoDestaqueProducao = indicacaoDestaqueProducao;
	}
	
}
