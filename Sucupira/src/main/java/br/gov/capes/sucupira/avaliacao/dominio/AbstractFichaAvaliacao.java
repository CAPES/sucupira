package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.MappedSuperclass;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.AbstractFichaAvaliacaoAdapter;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Entidade que represena o abstract de ficha de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
@MappedSuperclass
public abstract class AbstractFichaAvaliacao implements PersistDBLog, AbstractFichaAvaliacaoAdapter{
	
	/** Representa o preenchimento de um ficha de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_avaliacao_preenchida")
	protected FichaAvaliacaoPreenchida preenchimentoFicha;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Dara e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient responsável pela ficha de avaliação */
	@Transient
	protected FichaAvaliacao ficha;
	
	/** Transient responsável pela ficha de área de avaliação */
	@Transient
	protected FichaAreaAvaliacao fichaArea;
	
	/** Transient que verifica se existe o título de mestrado */
	@Transient
	protected boolean possuiMestrado;
	
	/** Transient que verifica se existe o título de doutorado */
	@Transient
	protected boolean possuiDoutorado;
	
	@Transient
	protected boolean emReconsideracao;
	
	public abstract Long getTipoAvaliacao();
	
	public abstract String getInstituicaoEnsino();
	
	public abstract String getNomePrograma();
	
	public abstract String getModalidade();
	
	public abstract String getAreaAvaliacao();
	
	public abstract String getNumeroAno();
	
	public abstract String getSituacaoEntidade();
	
	public abstract Programa getPrograma();
	
	@Transient
	public String notaAlterada;
	
	/**
	 * Indica a situação da do preechimento da ficha de avalaiação
	 * 
	 * @return
	 */
	public String getSituacaoPreenchimento(){
		if(preenchimentoFicha != null && preenchimentoFicha.getSituacao() != null
			&& preenchimentoFicha.getSituacao().getTipo() != null)
			return preenchimentoFicha.getSituacao().getTipo().getDescricao();
		else
			return "";
	}
	
	/**
	 * Indica que é uma avaliação de cursos novos
	 * 
	 * @return
	 */
	public boolean isAvaliacaoCursosNovos(){
		return getTipoAvaliacao() == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS;
	}
	
	/**
	 * Indica que é uma avaliação de programa
	 * 
	 * @return
	 */
	public boolean isAvaliacaoPrograma(){
		return getTipoAvaliacao() == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS;
	}
	
	/**
	 * Indica que é uma avaliação de minter/dinter
	 * 
	 * @return
	 */
	public boolean isAvaliacaoMinterDinter(){
		return getTipoAvaliacao() == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER;
	}
	
	public FichaAvaliacaoPreenchida getPreenchimentoFicha(){
		return preenchimentoFicha;
	}

	public void setPreenchimentoFicha(FichaAvaliacaoPreenchida preenchimentoFicha) {
		this.preenchimentoFicha = preenchimentoFicha;
	}
	
	public FichaAvaliacao getFicha() {
		return ficha;
	}
	
	public void setFicha(FichaAvaliacao ficha) {
		this.ficha = ficha;
	}
	
	public FichaAreaAvaliacao getFichaArea() {
		return fichaArea;
	}

	public void setFichaArea(FichaAreaAvaliacao fichaArea) {
		this.fichaArea = fichaArea;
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

	public boolean isPossuiMestrado() {
		return possuiMestrado;
	}

	public void setPossuiMestrado(boolean possuiMestrado) {
		this.possuiMestrado = possuiMestrado;
	}

	public boolean isPossuiDoutorado() {
		return possuiDoutorado;
	}

	public void setPossuiDoutorado(boolean possuiDoutorado) {
		this.possuiDoutorado = possuiDoutorado;
	}

	public boolean isEmReconsideracao() {
		return emReconsideracao;
	}

	public void setEmReconsideracao(boolean emReconsideracao) {
		this.emReconsideracao = emReconsideracao;
	}


	public String getNotaAlterada() {
		return notaAlterada;
	}

	public void setNotaAlterada(String notaAlterada) {
		this.notaAlterada = notaAlterada;
	}
	
}