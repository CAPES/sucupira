package br.gov.capes.sucupira.classificacao_producao.dominio;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

@Entity
@Table(name="INDICACAO_DESTAQUE_PRODUCAO",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class IndicacaoDestaqueTrabalhoConclusao extends AbstractIndicacaoDestaqueProducao implements Comparable<IndicacaoDestaqueTrabalhoConclusao>{
	
	@Column(name="NR_ORDEM", nullable = false)
	private Integer numeroOrdem;

	@OneToOne(mappedBy="indicacaoDestaqueProducao",fetch=FetchType.LAZY, optional=true)
	private IndicacaoDestaqueTrabalhoConclusaoDocumento documento;
	
	@Transient
	private long idProgramaOrigemMigracao;
	
	public IndicacaoDestaqueTrabalhoConclusao() {}
	
	public IndicacaoDestaqueTrabalhoConclusao(long id) {
		super();
		setId(id);
	}
	
	public Integer getNumeroOrdem() {
		return numeroOrdem;
	}

	public void setNumeroOrdem(Integer numeroOrdem) {
		this.numeroOrdem = numeroOrdem;
	}

	public IndicacaoDestaqueTrabalhoConclusaoDocumento getDocumento() {
		return documento;
	}

	public void setDocumento(IndicacaoDestaqueTrabalhoConclusaoDocumento documento) {
		this.documento = documento;
	}

	@Override
	public int compareTo(IndicacaoDestaqueTrabalhoConclusao o) {
		return getNumeroOrdem().compareTo(o.getNumeroOrdem());
	}

	public long getIdProgramaOrigemMigracao() {
		return idProgramaOrigemMigracao;
	}

	public void setIdProgramaOrigemMigracao(long idProgramaOrigemMigracao) {
		this.idProgramaOrigemMigracao = idProgramaOrigemMigracao;
	}

}
