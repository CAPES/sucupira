package br.gov.capes.sucupira.gestaoppg.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa a associação entre a clientela e o programa.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="clientela_programa", schema="ppg_gestao")
public class ClientelaPrograma implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_clientela_programa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_clientela_programa")
	private long id;
	
	/** Indica o detalhamento da clientela */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_clientela_detalhe_periodo")
	private ClientelaDetalhePeriodo clientela;
	
	/** Indica o programa associado a clientela */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Indica o calendário associado à clientela */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_calendario_evento")
	private CalendarioColetaDados calendario;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	public ClientelaPrograma() {
		
	}
	
	public ClientelaPrograma(ClientelaDetalhePeriodo clientela, Programa programa, CalendarioColetaDados calendario) {
		this.clientela = clientela;
		this.programa = programa;
		this.calendario = calendario;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ClientelaDetalhePeriodo getClientela() {
		return clientela;
	}

	public void setClientela(ClientelaDetalhePeriodo clientela) {
		this.clientela = clientela;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public CalendarioColetaDados getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioColetaDados calendario) {
		this.calendario = calendario;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((clientela == null) ? 0 : clientela.hashCode());
		result = prime * result + ((programa == null) ? 0 : programa.hashCode());
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ClientelaPrograma other = (ClientelaPrograma) obj;
		if (clientela == null) {
			if (other.clientela != null)
				return false;
		} else if (!clientela.equals(other.clientela))
			return false;
		if (programa == null) {
			if (other.programa != null)
				return false;
		} else if (!programa.equals(other.programa))
			return false;
		return true;
	}

}
