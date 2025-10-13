package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa a Natureza de um Projeto de Pesquisa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="natureza_projeto", schema="ppg_online")
public class NaturezaProjeto implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_NATUREZA_PROJETO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_natureza_projeto")
	private long id;
	
	/** Denominação da natureza do projeto */
	@Column(name="NM_NATUREZA_PROJETO")
	private String nome;
	
	/** Descrição da natureza do projeto */
	@Column(name="DS_NATUREZA_PROJETO")
	private String descricao;
	
	/** Sigla da natureza do projeto */
	@Column(name="SG_NATUREZA_PROJETO")
	private String sigla;
	
	/** Data de início do projeto */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_INICIO")
	private Date dataInicio;
	
	/** Data de fim do projeto */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_FIM")
	private Date dataFim;
	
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

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public String getSigla() {
		return sigla;
	}

	public void setSigla(String sigla) {
		this.sigla = sigla;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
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

}
