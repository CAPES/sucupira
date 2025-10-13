package br.gov.capes.sucupira.pcn.dominio;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name="prop_contextualizacao", schema="ppg_pcn")
public class PropostaContextualizacao implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_contextualizacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_contextualizacao")
	private long id;
	
	/** Representa a proposta de programa ou de curso */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma proposta;
	
	/** Missão */
	@Lob
	@Column(name="ds_missao", columnDefinition="CLOB")
	private String missao;

	/** Visão */
	@Lob
	@Column(name="ds_visao", columnDefinition="CLOB")
	private String visao;

	/** Valor Gerado */
	@Lob
	@Column(name="ds_valor_gerado", columnDefinition="CLOB")
	private String valorGerado;

	/** Objetivos */
	@Lob
	@Column(name="ds_objetivo", columnDefinition="CLOB")
	private String objetivos;

	/** Iniciativas e Metas */
	@Lob
	@Column(name="ds_iniciativa_meta", columnDefinition="CLOB")
	private String iniciativasMetas;

	/** Análise de Ambiente (oportunidades e ameaças) */
	@Lob
	@Column(name="ds_analise_ambiente", columnDefinition="CLOB")
	private String analiseAmbiente;

	/** Análise de Riscos */
	@Lob
	@Column(name="ds_analise_risco", columnDefinition="CLOB")
	private String analiseRisco;

	/** Política de Autoavaliação */
	@Lob
	@Column(name="ds_politica_autoavaliacao", columnDefinition="CLOB")
	private String politicaAutoavaliacao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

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

	public String getMissao() {
		return missao;
	}

	public void setMissao(String missao) {
		this.missao = missao;
	}

	public String getVisao() {
		return visao;
	}

	public void setVisao(String visao) {
		this.visao = visao;
	}

	public String getValorGerado() {
		return valorGerado;
	}

	public void setValorGerado(String valorGerado) {
		this.valorGerado = valorGerado;
	}

	public String getObjetivos() {
		return objetivos;
	}

	public void setObjetivos(String objetivos) {
		this.objetivos = objetivos;
	}

	public String getIniciativasMetas() {
		return iniciativasMetas;
	}

	public void setIniciativasMetas(String iniciativasMetas) {
		this.iniciativasMetas = iniciativasMetas;
	}

	public String getAnaliseAmbiente() {
		return analiseAmbiente;
	}

	public void setAnaliseAmbiente(String analiseAmbiente) {
		this.analiseAmbiente = analiseAmbiente;
	}

	public String getAnaliseRisco() {
		return analiseRisco;
	}

	public void setAnaliseRisco(String analiseRisco) {
		this.analiseRisco = analiseRisco;
	}

	public String getPoliticaAutoavaliacao() {
		return politicaAutoavaliacao;
	}

	public void setPoliticaAutoavaliacao(String politicaAutoavaliacao) {
		this.politicaAutoavaliacao = politicaAutoavaliacao;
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
	
	


}
