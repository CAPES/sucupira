package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa a Situação de um Projeto de Pesquisa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="TIPO_SITUACAO_PROJETO", schema="ppg_online")
public class SituacaoProjeto implements PersistDBLog{
	
	/** Indica a situação do projeto */
	public static final long EM_ANDAMENTO = 1;
	public static final long DESATIVADO = 2;
	public static final long CONCLUIDO = 3;
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_TIPO_SITUACAO_PROJETO")
	private long id;
	
	/** Denominação do projeto */
	@Column(name="nm_TIPO_SITUACAO_PROJETO")
	private String nome;
	
	/** Indica a descrição do projeto */
	@Column(name="ds_TIPO_SITUACAO_PROJETO")
	private String descricao;
	
	/** Indica a sigla da situação do projeto */
	@Column(name="sg_TIPO_SITUACAO_PROJETO")
	private String sigla;
	
	/** Indica a data de início do projeto */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_INICIO")
	private Date dataInicio;
	
	/** Indica a data de fim do projeto */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_FIM")
	private Date dataFim;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public SituacaoProjeto(long id){
		this.id = id;
	}
	
	public SituacaoProjeto(){
		
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getSigla() {
		return sigla;
	}

	public void setSigla(String sigla) {
		this.sigla = sigla;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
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

	public boolean isInativo(){
		return isDesativado() || isConcluido();
	}
	
	public boolean isEmAndamento(){
		return id == EM_ANDAMENTO;
	}
	
	public boolean isDesativado(){
		return id == DESATIVADO;
	}
	
	public boolean isConcluido(){
		return id == CONCLUIDO;
	}
}
