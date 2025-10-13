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

/**
 * Representa as sugestões de classificação dos veículos publicados de acordo dadas pelos consultores.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="sugestao_classificacao_veiculo", schema="ppg_qualis")
public class SugestaoClassificacaoVeiculo implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_sugestao_classificacao_veic", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_sugestao_classificacao_veic")
	private long id;
	
	/** Indica a classificação no qual será realizada a sugestão de classificação. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_classificacao_veiculo")
	private ClassificacaoVeiculo classificacao;
	
	/** Indica o veículo de publicação que foi classificado. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_veiculo_publicacao")
	private VeiculoPublicacao veiculo;
	
	/** Indica o consultor que realizou a sugestão. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_comissao_clientela_qualis")
	private ComissaoClientelaQualis consultor;
	
	/** Indica o estrato sugerido para a classificação do veículo. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_estrato")
	private Estrato estrato;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Transient
	private boolean alterado;
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		classificacao = new ClassificacaoVeiculo();
		veiculo = new VeiculoPublicacao();
		consultor = new ComissaoClientelaQualis();
		estrato = new Estrato();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ClassificacaoVeiculo getClassificacao() {
		return classificacao;
	}

	public void setClassificacao(ClassificacaoVeiculo classificacao) {
		this.classificacao = classificacao;
	}

	public VeiculoPublicacao getVeiculo() {
		return veiculo;
	}

	public void setVeiculo(VeiculoPublicacao veiculo) {
		this.veiculo = veiculo;
	}

	public ComissaoClientelaQualis getConsultor() {
		return consultor;
	}

	public void setConsultor(ComissaoClientelaQualis consultor) {
		this.consultor = consultor;
	}

	public Estrato getEstrato() {
		return estrato;
	}

	public void setEstrato(Estrato estrato) {
		this.estrato = estrato;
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
	
	public boolean isAlterado() {
		return alterado;
	}

	public void setAlterado(boolean alterado) {
		this.alterado = alterado;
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
		
		if(obj instanceof SugestaoClassificacaoVeiculo){
			if(this.getId() != 0)
				return ((SugestaoClassificacaoVeiculo)obj).getId() == this.getId();
		}
		return false;
	}
	
}