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
 * Representa as sugestões de produções intelectuais de acordo com as classificações realizadas pelos consultores.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="sugestao_classificacao_prod", schema="ppg_qualis")
public class SugestaoClassificacaoProducao implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_sugestao_classificacao_prod", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_sugestao_classificacao_prod")
	private long id;
	
	/** Indica a classificação no qual será realizada a sugestão de classificação. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_classificacao_producao")
	private ClassificacaoProducao classificacao;
	
	/** Indica a produção intelectual que está sendo classificada. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_producao_intelectual")
	private AddProducao producao;
	
	/** Indica o consultor que realizou a sugestão. */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_comissao_clientela_qualis")
	private ComissaoClientelaQualis consultor;
	
	/** Indica o estrato sugerido para a classificação da produção. */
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
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void inicializaDados(){
		classificacao = new ClassificacaoProducao();
		producao = new AddProducao();
		consultor = new ComissaoClientelaQualis();
		estrato = new Estrato();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ClassificacaoProducao getClassificacao() {
		return classificacao;
	}

	public void setClassificacao(ClassificacaoProducao classificacao) {
		this.classificacao = classificacao;
	}

	public AddProducao getProducao() {
		return producao;
	}

	public void setProducao(AddProducao producao) {
		this.producao = producao;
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
		
		if(obj instanceof SugestaoClassificacaoProducao){
			if(this.getId() != 0)
				return ((SugestaoClassificacaoProducao)obj).getId() == this.getId();
		}
		return false;
	}
	
}