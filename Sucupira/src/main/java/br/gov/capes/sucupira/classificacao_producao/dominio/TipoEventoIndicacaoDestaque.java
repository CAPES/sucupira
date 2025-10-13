package br.gov.capes.sucupira.classificacao_producao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(name="TIPO_EVENTO_INDICACAO",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class TipoEventoIndicacaoDestaque implements PersistDBLog {

	private static final long serialVersionUID = -8946230125299646132L;
	
	public static final long INDICACAO_DOCENTE = 1;
	public static final long INDICACAO_CICLO_AVALIATIVO = 2;
	public static final long INDICACAO_TCC_PRODUCAO = 3;
	public static final long INDICACAO_EGRESSO = 4;

	@Id
	@Column(name="ID_TIPO_EVENTO_INDICACAO",nullable=false)
	private long id;
	
	@Column(name="NM_TIPO_EVENTO_INDICACAO",nullable=false)
	private String nome;
	
	@Column(name="IN_ATIVO",nullable=false)
	private boolean ativo;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	private Date dhUltimaAlteracao;

	public TipoEventoIndicacaoDestaque() {}
	
	public TipoEventoIndicacaoDestaque(long id) {
		super();
		this.id = id;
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

	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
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

	public boolean isEventoIndicacaoDocente() {
		return this.id == INDICACAO_DOCENTE;
	}

	public boolean isEventoIndicacaoCicloAvaliativo() {
		return this.id == INDICACAO_CICLO_AVALIATIVO;
	}

	public boolean isEventoIndicacaoTrabalhoConclusao() {
		return this.id == INDICACAO_TCC_PRODUCAO;
	}

	public boolean isEventoIndicacaoEgresso() {
		return this.id == INDICACAO_EGRESSO;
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
		TipoEventoIndicacaoDestaque other = (TipoEventoIndicacaoDestaque) obj;
		if (id != other.id)
			return false;
		return true;
	}

}
