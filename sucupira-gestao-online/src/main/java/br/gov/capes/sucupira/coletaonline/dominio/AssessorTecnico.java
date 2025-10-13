package br.gov.capes.sucupira.coletaonline.dominio;
/*package br.gov.capes.sucupira.portal.ies.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;

@Entity
@Table(name="assessor_tecnico_REL", schema="ppg_online")
@PrimaryKeyJoinColumn(name="id_assessor_tecnico_REL")
public class AssessorTecnico extends RelacionamentoPessoa {
	
	@Transient
	PessoaFisica pessoaFisica;	
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DT_INICIO")
	private Date dataInicioVigencia;	
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DT_FIM")
	private Date dataFimVigencia;
	
	public AssessorTecnico() {
		
		super.setSubPapel(new PapelPessoa());
		super.getSubPapel().setPessoa(new Pessoa());
		super.getSubPapel().setTipoPapel(new TipoPapelPessoa());
		
		super.setSuperPapel(new PapelPessoa());
		super.getSuperPapel().setPessoa(new Pessoa());
		super.getSuperPapel().setTipoPapel(new TipoPapelPessoa());
		
		
		pessoaFisica = new PessoaFisica();
		
	}

	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public EnderecoFisico getEnderecoFisico() {
		return pessoaFisica.getEnderecoFisico();
	}

	public void setEnderecoFisico(EnderecoFisico enderecoFisico) {
		pessoaFisica.setEnderecoFisico(enderecoFisico);
	}

	public Date getDataInicioVigencia() {
		return dataInicioVigencia;
	}

	public void setDataInicioVigencia(Date dataInicioVigencia) {
		this.dataInicioVigencia = dataInicioVigencia;
	}

	public Date getDataFimVigencia() {
		return dataFimVigencia;
	}

	public void setDataFimVigencia(Date dataFimVigencia) {
		this.dataFimVigencia = dataFimVigencia;
	}	
	
}
*/