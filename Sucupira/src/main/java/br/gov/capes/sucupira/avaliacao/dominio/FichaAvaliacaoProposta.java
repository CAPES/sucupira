package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;
import java.util.List;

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

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Representa a associação do que foi preenchido na ficha de avaliação de uma proposta 
 * de cursos novos
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="ficha_avaliacao_proposta", schema="ppg_avaliacao")
public class FichaAvaliacaoProposta extends AbstractFichaAvaliacao{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_ficha_avaliacao_proposta", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_ficha_avaliacao_proposta")
	private long id;
	
	/** Representa a proposta de programa */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma proposta;
	
	/** Indica a data de reunião */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_reuniao")
	private Date dataReuniao;
	
	/** Representa a data de homologação de ficha de avaliação */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_recomendacao")
	private Date dataHomologacao;
	
	/** Representa a data de homologação de ficha de reconsideração da avaliação */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_recomendacao_recon")
	private Date dataHomologacaoReconsideracao;
	
	/** Representa a etapa na qual a ficha foi homologada pelo CTC*/
	@Transient
	private EtapaAvaliacao etapaHomologacao;

	@Transient
	private ContextoAvaliacao clientelaHomologacao;
	
	@Transient
	private List<RecursoAvaliacaoProposta> recursos;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		preenchimentoFicha = new FichaAvaliacaoPreenchida();
		preenchimentoFicha.inicializaDados();
		proposta = new PropostaPrograma();
		proposta.inicializaDados();
	}
	
	@Override
	public Long getTipoAvaliacao() {
		return TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS;
	}
	
	@Override
	public String getInstituicaoEnsino() {
		if(proposta.getIntituicaoEnsino() != null)
			return proposta.getIntituicaoEnsino().getInstituicao().getNomeSigla();
		else
			return "";
	}

	@Override
	public String getNomePrograma() {
		return proposta.getDescricaoPrograma();
	}

	@Override
	public String getModalidade() {
		return proposta.getModalidade().getNome();
	}

	@Override
	public String getAreaAvaliacao() {
		return proposta.getAreaAvaliacao().getNome();
	}

	@Override
	public String getSituacaoEntidade() {
		return proposta.getSituacao().getTipo().getNome();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaPrograma getProposta() {
		return proposta;
	}

	public void setProposta(PropostaPrograma proposta) {
		this.proposta = proposta;
	}

	public Date getDataReuniao() {
		return dataReuniao;
	}

	public void setDataReuniao(Date dataReuniao) {
		this.dataReuniao = dataReuniao;
	}

	public Date getDataHomologacao() {
		return dataHomologacao;
	}

	public void setDataHomologacao(Date dataHomologacao) {
		this.dataHomologacao = dataHomologacao;
	}
	
	public Date getDataHomologacaoReconsideracao() {
		return dataHomologacaoReconsideracao;
	}

	public void setDataHomologacaoReconsideracao(Date dataHomologacaoReconsideracao) {
		this.dataHomologacaoReconsideracao = dataHomologacaoReconsideracao;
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
		
		if(obj instanceof FichaAvaliacaoProposta){
			if(this.getId() != 0)
				return ((FichaAvaliacaoProposta)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public String getNumeroAno() {
		if(ValidatorUtil.isNotEmpty(proposta))
			return proposta.getNumeroAno();
		else return "";
	}
	
	public EtapaAvaliacao getEtapaHomologacao() {
		return etapaHomologacao;
	}
	
	public void setEtapaHomologacao(EtapaAvaliacao etapaHomologacao) {
		this.etapaHomologacao = etapaHomologacao;
	}

	public ContextoAvaliacao getClientelaHomologacao() {
		return clientelaHomologacao;
	}

	public void setClientelaHomologacao(ContextoAvaliacao clientelaHomologacao) {
		this.clientelaHomologacao = clientelaHomologacao;
	}

	@Override
	public Programa getPrograma() {
		return proposta.getPrograma();
	}

	public List<RecursoAvaliacaoProposta> getRecursos() {
		return recursos;
	}

	public void setRecursos(List<RecursoAvaliacaoProposta> recursos) {
		this.recursos = recursos;
	}

}