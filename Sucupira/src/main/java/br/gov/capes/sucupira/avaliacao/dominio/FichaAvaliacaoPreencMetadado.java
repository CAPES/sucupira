package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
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

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;

/**
 * Representa os dados preenchidos dos complementos de uma ficha de avaliação pelo consultor
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="ficha_ava_preenc_metadado", schema="ppg_avaliacao")
public class FichaAvaliacaoPreencMetadado implements PersistDBLog, ICloneable<FichaAvaliacaoPreencMetadado>{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_avaliacao.sq_ficha_ava_preenc_metadado", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_ficha_ava_preenc_metadado")
	private long id;
	
	/** Representa os dados preenchidos de uma ficha de avaliação */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_ficha_avaliacao_preenchida")
	private FichaAvaliacaoPreenchida preenchimentoFicha;
	
	/** Representa os quesitos preenchidos da ficha de avaliação */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_detalhe_metadado_programa")
	private DetalheMetadadoPrograma detalhe;
	
	/** Representa os quesitos da ficha de avaliação */
	@Lob
	@Column(name="tx_conteudo_metadado")
	private String conteudo;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	@Override
	public FichaAvaliacaoPreencMetadado clone() {
		FichaAvaliacaoPreencMetadado conteudo = CloneUtil.clone(this);
		conteudo.detalhe = CloneUtil.clone(this.detalhe);
		return conteudo;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public FichaAvaliacaoPreenchida getPreenchimentoFicha() {
		return preenchimentoFicha;
	}

	public void setPreenchimentoFicha(FichaAvaliacaoPreenchida preenchimentoFicha) {
		this.preenchimentoFicha = preenchimentoFicha;
	}

	public DetalheMetadadoPrograma getDetalhe() {
		return detalhe;
	}

	public void setDetalhe(DetalheMetadadoPrograma detalhe) {
		this.detalhe = detalhe;
	}

	public String getConteudo() {
		return conteudo;
	}

	public void setConteudo(String conteudo) {
		this.conteudo = conteudo;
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
