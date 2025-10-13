package br.gov.capes.sucupira.classificacao_producao.dominio;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;

@Entity
@Table(name="INDICACAO_DESTAQUE_PRODUCAO",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class IndicacaoDestaqueProducao extends AbstractIndicacaoDestaqueProducao implements Comparable<IndicacaoDestaqueProducao>{

	@Column(name="NR_ORDEM", nullable = false)
	private Integer numeroOrdem;

	@OneToOne(mappedBy="indicacaoDestaqueProducao",fetch=FetchType.LAZY, optional=true)
	private IndicacaoDestaqueProducaoDocumento documento;
	
	@Transient
	private long idProgramaOrigemMigracao;
	
	@Transient
	private Long idDocumento;
	
	@Transient
	private ProgramaInstituicaoEnsinoAdapter programaIes;
	
	public IndicacaoDestaqueProducao() {
		super();
	}
	
	public IndicacaoDestaqueProducao(long id) {
		super();
		setId(id);
	}
	
	public Integer getNumeroOrdem() {
		return numeroOrdem;
	}

	public void setNumeroOrdem(Integer numeroOrdem) {
		this.numeroOrdem = numeroOrdem;
	}

	public IndicacaoDestaqueProducaoDocumento getDocumento() {
		return documento;
	}

	public void setDocumento(IndicacaoDestaqueProducaoDocumento documento) {
		this.documento = documento;
	}

	@Override
	public int compareTo(IndicacaoDestaqueProducao o) {
		return getNumeroOrdem().compareTo(o.getNumeroOrdem());
	}

	public long getIdProgramaOrigemMigracao() {
		return idProgramaOrigemMigracao;
	}

	public void setIdProgramaOrigemMigracao(long idProgramaOrigemMigracao) {
		this.idProgramaOrigemMigracao = idProgramaOrigemMigracao;
	}

	public Long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(Long idDocumento) {
		this.idDocumento = idDocumento;
	}

	public ProgramaInstituicaoEnsinoAdapter getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ProgramaInstituicaoEnsinoAdapter programaIes) {
		this.programaIes = programaIes;
	}
	
	
	
}
