package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa o tipo de sub diligênia
 * 
 * @author Taeko Elias
 *
 */
@Entity
@Table(name="tp_sub_diligencia", schema="ppg_avaliacao")
public class TipoSubDiligencia implements PersistDBLog {

	public final static long DOCUMENTAL = 1;
	public final static String DOCUMENTAL_DESC = "DILIGÊNCIA DOCUMENTAL";
	public final static long VISITA = 2;
	public final static String VISITA_DESC = "DILIGÊNCIA DE VISITA";
	public final static long COMISSAO = 3;
	public final static String COMISSAO_DESC = "DILIGÊNCIA Á COMISSÃO";
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_tp_sub_diligencia", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_tp_sub_diligencia")
	private long id;
	
	/** Indica o nome do tipo da sub diligência */
	@Column(name="nm_tp_sub_diligencia")
	private String nome;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		if (nome != null)
			return nome;
		else {
			if (isSubDiligenciaComissao())
				return COMISSAO_DESC;
			else if (isSubDiligenciaDocumental())
				return DOCUMENTAL_DESC;
			else if (isSubDiligenciaVisita())
				return VISITA_DESC;
			else
				return null;
		}
	}

	public void setNome(String nome) {
		this.nome = nome;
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
	
	public boolean isSubDiligenciaVisita(){
		return this.id == VISITA;
	}
	
	public boolean isSubDiligenciaDocumental(){
		return this.id == DOCUMENTAL;
	}
	
	public boolean isSubDiligenciaComissao(){
		return this.id == COMISSAO;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof TipoSubDiligencia){
			if(this.getId() != 0)
				return ((TipoSubDiligencia)obj).getId() == this.getId();
		}
		return false;
	}
}
