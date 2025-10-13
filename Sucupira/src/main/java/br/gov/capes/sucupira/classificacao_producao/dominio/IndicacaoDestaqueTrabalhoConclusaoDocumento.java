package br.gov.capes.sucupira.classificacao_producao.dominio;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Entity
@Table(name="INDICACAO_DESTAQUE_DOCUMENTO",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class IndicacaoDestaqueTrabalhoConclusaoDocumento extends AbstractIndicacaoDestaqueDocumento<IndicacaoDestaqueTrabalhoConclusao>{

	public static final long MAX_SIZE_FILE_MB = 10;
	
	public static final List<String> CONTENT_TYPE_VALID; 
	
	static{
		CONTENT_TYPE_VALID = new ArrayList<String>();
		CONTENT_TYPE_VALID.add("application/msword");
		CONTENT_TYPE_VALID.add("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
		CONTENT_TYPE_VALID.add("application/pdf");
		CONTENT_TYPE_VALID.add("application/vnd.oasis.opendocument.text");
		CONTENT_TYPE_VALID.add("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
		CONTENT_TYPE_VALID.add("application/vnd.ms-excel");
	};
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_INDICACAO_DESTAQUE_PRODUCAO", nullable = false)
	private IndicacaoDestaqueTrabalhoConclusao indicacaoDestaqueProducao;

	@Override
	public IndicacaoDestaqueTrabalhoConclusao getIndicacaoDestaqueProducao() {
		return indicacaoDestaqueProducao;
	}

	@Override
	public void setIndicacaoDestaqueProducao(IndicacaoDestaqueTrabalhoConclusao indicacaoDestaqueProducao) {
		this.indicacaoDestaqueProducao = indicacaoDestaqueProducao;
	}
	
}
