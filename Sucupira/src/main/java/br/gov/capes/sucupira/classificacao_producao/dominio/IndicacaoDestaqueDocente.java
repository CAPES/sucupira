package br.gov.capes.sucupira.classificacao_producao.dominio;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;

@Entity
@Table(name="INDICACAO_DESTAQUE_PRODUCAO",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class IndicacaoDestaqueDocente extends AbstractIndicacaoDestaqueProducao{

	@Fetch(FetchMode.JOIN)
	@ManyToOne
	@JoinColumn(name="id_add_docente", nullable = false)
	private AddDocente addDocente;
	
	@ManyToOne
	@JoinColumn(name="id_pessoa", nullable = false)
	private PessoaFisica pessoaFisica;

	@OneToOne(mappedBy="indicacaoDestaqueProducao",fetch=FetchType.EAGER, optional=true)
	private IndicacaoDestaqueDocenteDocumento documento;
	
	@Transient
	private boolean isTcc;

	@Transient
	private Long idProgramaOrigemMigracao;

	@Transient
	private Long idDocuento;
	
	public IndicacaoDestaqueDocente() {}
	
	public IndicacaoDestaqueDocente(long id) {
		super();
		setId(id);
	}
	
	
	public AddDocente getAddDocente() {
		return addDocente;
	}

	public void setAddDocente(AddDocente addDocente) {
		this.addDocente = addDocente;
	}

	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public IndicacaoDestaqueDocenteDocumento getDocumento() {
		return documento;
	}

	public void setDocumento(IndicacaoDestaqueDocenteDocumento documento) {
		this.documento = documento;
	}

	public boolean isTcc() {
		return isTcc;
	}

	public void setTcc(boolean isTcc) {
		this.isTcc = isTcc;
	}

	public Long getIdProgramaOrigemMigracao() {
		return idProgramaOrigemMigracao;
	}

	public void setIdProgramaOrigemMigracao(Long idProgramaOrigemMigracao) {
		this.idProgramaOrigemMigracao = idProgramaOrigemMigracao;
	}

	public Long getIdDocuento() {
		return idDocuento;
	}

	public void setIdDocuento(Long idDocuento) {
		this.idDocuento = idDocuento;
	}
}
