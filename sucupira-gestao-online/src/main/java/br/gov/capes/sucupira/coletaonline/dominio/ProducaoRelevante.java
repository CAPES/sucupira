package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Representa as produções intelectuais relevantes
 * 
 * @author Mário Melo
 *
 */

@Entity
@Table(name="RELEVANCIA_PRODUCAO", schema="ppg_online")
public class ProducaoRelevante implements PersistDBLog{
	
	/** Constante que indica o número máximo  de produções relevantes. */
	public final static int MAX_PRODUCOES = 5;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_RELEVANCIA_PRODUCAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_RELEVANCIA_PRODUCAO")
	private long id;
	
	/** Representa a produção intelectual */
	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="ID_PRODUCAO_INTELECTUAL")
	private Producao producao;

	/** Representa o programa de pós-graduação */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Representa o número da ordem das produções */
	@Column(name="NR_ORDEM")
	private long nrOrdem;
	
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

	public Producao getProducao() {
		return producao;
	}

	public void setProducao(Producao producao) {
		this.producao = producao;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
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

	public long getNrOrdem() {
		return nrOrdem;
	}

	public void setNrOrdem(long nrOrdem) {
		this.nrOrdem = nrOrdem;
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
		
		if(obj instanceof ProducaoRelevante){
			if(this.getId() != 0)
				return ((ProducaoRelevante)obj).getId() == this.getId();
		}
		return false;
	}
}
