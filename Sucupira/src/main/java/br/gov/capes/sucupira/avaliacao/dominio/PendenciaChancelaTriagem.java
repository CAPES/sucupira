package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Entidade que representa uma pendência em Chancela e Triagem
 * 
 * @author Taeko Elias
 *
 */
@Entity
@Table(name="pendencia_chancela_triagem", schema="ppg_avaliacao")
public class PendenciaChancelaTriagem implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_pendencia_chancela_triagem", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_pendencia_chancela_triagem")
	private long id;
	
	/** Representa a prosposta em pendência */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma proposta;
	
	/** Representa o autor da proposta */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_relacionamento")
	private RelacionamentoPessoa pessoa;
	
	/** Representa a área de conhecimento atual */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_area_conhecimento_atual")
	private AreaConhecimento areaConhecimentoAtual;
	
	/** Representa a nova área de conhecimento */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_area_conhecimento_nova")
	private AreaConhecimento areaConhecimentoNova;
	
	/** Justificativa da pendência */
	@Column(name="tx_triagem",columnDefinition = "clob")
	private String justificativa;
	
	/** Data da chancela/triagem */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dt_chancela_triagem")
	private Date dtChancelaTriagem;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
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

	public PropostaPrograma getProposta() {
		return proposta;
	}

	public void setProposta(PropostaPrograma proposta) {
		this.proposta = proposta;
	}

	public RelacionamentoPessoa getPessoa() {
		return pessoa;
	}

	public void setPessoa(RelacionamentoPessoa pessoa) {
		this.pessoa = pessoa;
	}

	public AreaConhecimento getAreaConhecimentoAtual() {
		return areaConhecimentoAtual;
	}

	public void setAreaConhecimentoAtual(AreaConhecimento areaConhecimento) {
		this.areaConhecimentoAtual = areaConhecimento;
	}

	public AreaConhecimento getAreaConhecimentoNova() {
		return areaConhecimentoNova;
	}

	public void setAreaConhecimentoNova(AreaConhecimento areaConhecimentoNova) {
		this.areaConhecimentoNova = areaConhecimentoNova;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public Date getDtChancelaTriagem() {
		return dtChancelaTriagem;
	}

	public void setDtChancelaTriagem(Date dtChancelaTriagem) {
		this.dtChancelaTriagem = dtChancelaTriagem;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof PendenciaChancelaTriagem){
			if(this.getId() != 0)
				return ((PendenciaChancelaTriagem)obj).getId() == this.getId();
		}
		return false;
	}
}
