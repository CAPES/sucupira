package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Representa uma resposta dada a um determinado {@link DetalheMetadadoPrograma} pelos 
 * coordenadores de programa de pós graduação
 * 
 * @author Bernardo Souza
 *
 */
@Entity
@Table(name="conteudo_metadado",schema="ppg_online")
public class ConteudoMetadado implements PersistDBLog {

	/** Chave primária da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_conteudo_metadado", allocationSize=1)
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_conteudo_metadado")
	private long id;
	
	/** Programa associado ao coordenador que respondeu o quesito */
	@ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Quesito respondido pelo coordenador */
	@ManyToOne
	@JoinColumn(name="id_detalhe_metadado")
	private DetalheMetadadoPrograma detalheMetadado;
	
	/** Conteúdo da resposta dada pelo coordenador */
	@Lob
	@Column(name="TX_CONTEUDO_METADADO",columnDefinition="clob")
	private String vlConteudoMetadado;
	
	/** Data de cadastro da entidade */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_inicio")
	private Date dhInicio;

	/** Data de remoção da entidade */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim")
	private Date dhFim;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public DetalheMetadadoPrograma getDetalheMetadado() {
		return detalheMetadado;
	}

	public void setDetalheMetadado(DetalheMetadadoPrograma detalheMetadado) {
		this.detalheMetadado = detalheMetadado;
	}

	public String getVlConteudoMetadado() {
		return vlConteudoMetadado;
	}

	public void setVlConteudoMetadado(String vlConteudoMetadado) {
		this.vlConteudoMetadado = vlConteudoMetadado;
	}

	public Date getDhInicio() {
		return dhInicio;
	}

	public void setDhInicio(Date dhInicio) {
		this.dhInicio = dhInicio;
	}

	public Date getDhFim() {
		return dhFim;
	}

	public void setDhFim(Date dhFim) {
		this.dhFim = dhFim;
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
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof ConteudoMetadado)
			return ((ConteudoMetadado)obj).getId() == id;
		
		return false;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
}
