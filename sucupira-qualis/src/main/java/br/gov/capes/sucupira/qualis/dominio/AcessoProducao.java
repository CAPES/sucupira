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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

/**
 * Representa a permissão que os coordenadores e consultores terão para visualizar as produções intelectuais em um determinado evento.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="acesso_producao_intelectual", schema="ppg_qualis")
public class AcessoProducao implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_acesso_producao_intelectual", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_acesso_producao_intelectual")
	private long id;
	
	/** Indica o evento e área de classificação que foi dado a permissão. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_fase_evento_area")
	private FaseEventoArea eventoArea;
	
	/** Indica a produção intelectual que foi dado a permissão. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_producao_intelectual")
	private AddProducao producao;
	
	/** Indica a produção intelectual que foi dado a permissão. */
	@Column(name="id_producao_intelectual")
	private long idProducaoIntelectual;
	
	/** Indica se o coordenador da área de avaliação possui acesso. */
	@Column(name="in_acesso_coordenador")
	private boolean acessoCoordenador;
	
	/** Indica se o consultor possui acesso. */
	@Column(name="in_acesso_comissao")
	private boolean acessoComissao;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		eventoArea = new FaseEventoArea();
		producao = new AddProducao();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public FaseEventoArea getEventoArea() {
		return eventoArea;
	}

	public void setEventoArea(FaseEventoArea eventoArea) {
		this.eventoArea = eventoArea;
	}

	public AddProducao getProducao() {
		return producao;
	}

	public void setProducao(AddProducao producao) {
		this.producao = producao;
	}
	
	public long getProducaoIntelectual() {
		return idProducaoIntelectual;
	}

	public void setProducaoIntelectual(long idProducaoIntelectual) {
		this.idProducaoIntelectual = idProducaoIntelectual;
	}

	public boolean isAcessoCoordenador() {
		return acessoCoordenador;
	}

	public void setAcessoCoordenador(boolean acessoCoordenador) {
		this.acessoCoordenador = acessoCoordenador;
	}

	public boolean isAcessoComissao() {
		return acessoComissao;
	}

	public void setAcessoComissao(boolean acessoComissao) {
		this.acessoComissao = acessoComissao;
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
		
		if(obj instanceof AcessoProducao){
			if(this.getId() != 0)
				return ((AcessoProducao)obj).getId() == this.getId();
		}
		return false;
	}
	
}