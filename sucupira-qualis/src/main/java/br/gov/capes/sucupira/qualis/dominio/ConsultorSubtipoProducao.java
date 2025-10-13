package br.gov.capes.sucupira.qualis.dominio;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;

/**
 * Responsável por associar um consultor do qualis a um subtipo de produção.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="consultor_subtipo_producao",schema="ppg_qualis")
public class ConsultorSubtipoProducao implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_consultor_subtipo_producao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_consultor_subtipo_producao")
	private long id;
	
	/** Indica o consultor que terá a permissão. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_comissao_clientela_qualis")
	private ComissaoClientelaQualis consultor;
	
	/** Indica o subtipo de produção em que o consultor terá permissão. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tp_subtp_producao")
	private SubtipoProducao subtipoProducao;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Atributo auxiliar para visualização. */
	@Transient
	private String subtipo;
	
	public String getSubtipo() {
		return subtipo;
	}

	public void setSubtipo(String subtipo) {
		this.subtipo = subtipo;
	}

	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		consultor = new ComissaoClientelaQualis();
		subtipoProducao = new SubtipoProducao();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ComissaoClientelaQualis getConsultor() {
		return consultor;
	}

	public void setConsultor(ComissaoClientelaQualis consultor) {
		this.consultor = consultor;
	}

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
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
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof ConsultorSubtipoProducao){
			if(this.getId() != 0)
				return ((ConsultorSubtipoProducao)obj).getId() == this.getId();
		}
		return false;
	}
	
}