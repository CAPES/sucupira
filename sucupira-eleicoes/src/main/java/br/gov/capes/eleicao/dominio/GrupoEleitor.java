package br.gov.capes.eleicao.dominio;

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
 * 
 * 
 * @author Sucupira-01
 *
 */
@Entity
@Table(name="GRUPO_ELEITOR", schema="PPG_ELEICAO")
public class GrupoEleitor implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_eleicao.sq_grupo_eleitor", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_grupo_eleitor")
	private long id;
	
	@Column(name="nm_grupo_eleitor")
	private String nome;
	
	@Column(name="ds_grupo_eleitor")
	private String descricao;
	
	@Column(name="ds_consulta")
	private String consulta;
	
	@Column(name="qt_min_indicacoes")
	private Integer qtdMinIndicacoes;
	
	@Column(name="qt_max_indicacoes")
	private Integer qtdMaxIndicacoes;
	
	@Column(name="qt_docente_mesmo_programa")
	private Integer qtdMaxDocenteMesmoPrograma;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_cadastro")
	private Date dataCadastro;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Indica se o registro está ativo*/
	@Column(name="IN_ATIVO")
	private boolean ativo;
	
	public GrupoEleitor() {
		this.ativo = true;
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

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public String getConsulta() {
		return consulta;
	}

	public void setConsulta(String consulta) {
		this.consulta = consulta;
	}

	public Integer getQtdMinIndicacoes() {
		return qtdMinIndicacoes;
	}

	public void setQtdMinIndicacoes(Integer qtdMinIndicacoes) {
		this.qtdMinIndicacoes = qtdMinIndicacoes;
	}

	public Integer getQtdMaxIndicacoes() {
		return qtdMaxIndicacoes;
	}

	public void setQtdMaxIndicacoes(Integer qtdMaxIndicacoes) {
		this.qtdMaxIndicacoes = qtdMaxIndicacoes;
	}

	public Integer getQtdMaxDocenteMesmoPrograma() {
		return qtdMaxDocenteMesmoPrograma;
	}

	public void setQtdMaxDocenteMesmoPrograma(Integer qtdMaxDocenteMesmoPrograma) {
		this.qtdMaxDocenteMesmoPrograma = qtdMaxDocenteMesmoPrograma;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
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
	
	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		GrupoEleitor other = (GrupoEleitor) obj;
		if (id != other.id)
			return false;
		return true;
	}
}