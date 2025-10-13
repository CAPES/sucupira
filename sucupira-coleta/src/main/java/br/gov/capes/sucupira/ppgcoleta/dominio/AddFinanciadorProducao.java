package br.gov.capes.sucupira.ppgcoleta.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBColeta;

/**
 * Representa uma foto dos principais dados dos financiadores de um trabalho de conclusão
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_producao_agencia", schema="ppg_coleta")
public class AddFinanciadorProducao implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.SQ_ADD_PRODUCAO_AGENCIA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_producao_agencia")
	private long id;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Representa os principais dados de produção intelectual e trabalho de conclusão */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_producao_intelectual")
	private AddProducao addProducao;
	
	/** Representa os principais dados referente ao Financiador */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_agencia_fomento")
	private AddFinanciador addFinanciador;
	
	/** Indica a quantidade de meses */
	@Column(name="qt_mes")
	private long qtdMeses;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que a produção intelectual */
	@Transient
	private long idProducao;
	
	/** Transient que indica o programa financiador */
	@Transient
	private long idProgramaFinanciador;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public AddProducao getAddProducao() {
		return addProducao;
	}

	public void setAddProducao(AddProducao addProducao) {
		this.addProducao = addProducao;
	}

	public AddFinanciador getAddFinanciador() {
		return addFinanciador;
	}

	public void setAddFinanciador(AddFinanciador addFinanciador) {
		this.addFinanciador = addFinanciador;
	}

	public long getQtdMeses() {
		return qtdMeses;
	}

	public void setQtdMeses(long qtdMeses) {
		this.qtdMeses = qtdMeses;
	}

	public long getIdProducao() {
		return idProducao;
	}

	public void setIdProducao(long idProducao) {
		this.idProducao = idProducao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof AddFinanciadorProducao){
			if(this.getId() != 0)
				return ((AddFinanciadorProducao)obj).getId() == this.getId();
		}
		return false;
	}

	public long getIdProgramaFinanciador() {
		return idProgramaFinanciador;
	}

	public void setIdProgramaFinanciador(long idProgramaFinanciador) {
		this.idProgramaFinanciador = idProgramaFinanciador;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

}
