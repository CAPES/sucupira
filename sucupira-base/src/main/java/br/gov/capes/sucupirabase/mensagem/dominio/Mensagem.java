package br.gov.capes.sucupirabase.mensagem.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Entidade geral, responsável por generalizar a estrutura de mensagens, abrigando os campos comuns a todas as especializações.
 * 
 * @author gabrielAR
 *
 */
@Entity
@Table(name="MENSAGEM", schema="PPG_INFORMACAO")
public class Mensagem implements PersistDBLog {

	/* Identificador da entidade responsável por diferenciar as mensagens cadastradas. */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="PPG_INFORMACAO.SQ_MENSAGEM", allocationSize = 1)
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="seqGenerator")
	@Column(name="ID_MENSAGEM")
	private long id;
	
	/* Título da mensagem a ser apresentada ao usuário. */
	@Column(name="DS_TITULO")
	private String titulo;

	/* Mensagem a ser apresentada ao usuário. */
	@Column(name="DS_MENSAGEM")
	private String descricao;
	
	/* Data e hora de ínicio da vigência de apresentação da mensagem ao usuário. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_INICIO")
	private Date dhInicio;
	
	/* Data e hora de fim da vigência de apresentação da mensagem ao usuário. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_FIM")
	private Date dhFim;
	
	/* Data e hora da última alteração na mensagem. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;
	
	/** Usuário responsável pela última alteração na mensagem. */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy="mensagem")
	private List<MensagemTipoPapel> listaMTP;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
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

	@Override
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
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
		Mensagem other = (Mensagem) obj;
		if (id != other.id)
			return false;
		return true;
	}

	public List<MensagemTipoPapel> getListaMTP() {
		return listaMTP;
	}

	public void setListaMTP(List<MensagemTipoPapel> listaMTP) {
		this.listaMTP = listaMTP;
	}
	
	public String getPapeisAssociados() {
		String retorno = "";
		
		if (ValidatorUtil.isNotEmpty(listaMTP)) {
			for (int i = 0; i < listaMTP.size(); i++) {
				retorno += listaMTP.get(i).getTipoPapel().getDescricao() + (i == (listaMTP.size() - 1) ? "" : ", ");
			}
		}
		
		return retorno;
	}
	
}