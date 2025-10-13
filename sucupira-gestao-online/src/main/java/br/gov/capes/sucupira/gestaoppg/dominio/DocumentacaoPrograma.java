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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade responsável por armazenar as associação entre a documentação e o programa
 * 
 * @author taeko
 *
 */

@Entity
@Table(schema="PPG_GESTAO",name="DOCUMENTACAO_PROGRAMA")
public class DocumentacaoPrograma implements PersistDBLog {

	/** Identificador da entidade */
	@Id
	@Column(name="ID_DOCUMENTACAO_PROGRAMA")
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_GESTAO.SQ_DOCUMENTACAO_PROGRAMA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	private long id;
	
	/** Programa associado a documentação */
	@ManyToOne
	@Fetch(FetchMode.JOIN) 
    @JoinColumn(name="ID_PROGRAMA")
	private Programa programa;
	
	/** Detalhamento da documentação vinculada ao programa */
	@ManyToOne
	@Fetch(FetchMode.JOIN) 
    @JoinColumn(name="ID_DOCUMENTACAO_DETALHE")
	private DocumentacaoDetalhe detalhe;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Column(name="DH_ULTIMA_ALTERACAO")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public DocumentacaoDetalhe getDetalhe() {
		return detalhe;
	}

	public void setDetalhe(DocumentacaoDetalhe detalhe) {
		this.detalhe = detalhe;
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
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	@Override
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
		
		if(obj instanceof DocumentacaoPrograma){
			if(this.getId() != 0)
				return ((DocumentacaoPrograma)obj).getId() == this.getId();
		}
		return false;
	}
	
}
