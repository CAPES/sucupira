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

/**
 * Representa a permissão que os coordenadores e consultores terão para visualizar veículos de publicação em um determinado evento.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="acesso_veiculo_publicacao", schema="ppg_qualis")
public class AcessoVeiculoPublicacao implements PersistDBLog, Comparable<AcessoVeiculoPublicacao>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_acesso_veiculo_publicacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_acesso_veiculo_publicacao")
	private long id;
	
	/** Indica o evento de classificação que foi dado a permissão. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_evento_area_avaliacao")
	private FaseEventoArea eventoArea;
	
	/** Indica o veiculo de publicação que foi dado a permissão. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_veiculo_publicacao")
	private VeiculoPublicacao veiculo;
	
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
		veiculo = new VeiculoPublicacao();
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

	public VeiculoPublicacao getVeiculo() {
		return veiculo;
	}

	public void setVeiculo(VeiculoPublicacao veiculo) {
		this.veiculo = veiculo;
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
		
		if(obj instanceof AcessoVeiculoPublicacao){
			if(this.getId() != 0)
				return ((AcessoVeiculoPublicacao)obj).getId() == this.getId();
		}
		return false;
	}
	
	@Override
	public int compareTo(AcessoVeiculoPublicacao a) {
		return veiculo.compareTo(a.getVeiculo());
	}
	
}