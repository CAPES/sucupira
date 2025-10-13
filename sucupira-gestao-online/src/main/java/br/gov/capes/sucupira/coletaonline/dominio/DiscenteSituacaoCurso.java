package br.gov.capes.sucupira.coletaonline.dominio;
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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Relacionamento entre o Discente Curso e a Situação do Discente
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="discente_situacao_curso", schema="ppg_online")
public class DiscenteSituacaoCurso implements PersistDBLog,ICloneable<DiscenteSituacaoCurso> {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_discente_situacao_curso", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_discente_situacao_curso")
	private long id;
	
	/** Representa a situação de Discente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_TP_DISCENTE_SITUACAO")
	private DiscenteSituacao discenteSituacao;
	
	/** Representa as informações do Discente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_discente")
	private Discente discente;
	
	/** Representa a data de cadastro da situação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_CADASTRO")
	private Date dataCadastro;
	
	/** Representa a data de situação atual */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_SITUACAO")
	private Date data;
	
	/** Indica a evidência de alteração */
	@Column(name="DS_EVIDENCIA_ALTERACAO")
	private String dsEvidenciaAlteracao;

	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa o identificador da situação do legado */
	@Transient
	private long idSituacaoLegado;
	
	public DiscenteSituacaoCurso clone(){
		DiscenteSituacaoCurso clone = new DiscenteSituacaoCurso();
		clone.id = this.id;
		clone.discenteSituacao = CloneUtil.clone(this.discenteSituacao);
		clone.discente = CloneUtil.clone(this.discente);
		if (dataCadastro != null)
			clone.dataCadastro = (Date) this.dataCadastro.clone();
		if (data != null)
			clone.data = (Date) this.data.clone();
		clone.dsEvidenciaAlteracao = this.dsEvidenciaAlteracao;
		
		return clone;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}	

	public DiscenteSituacao getDiscenteSituacao() {
		return discenteSituacao;
	}

	public void setDiscenteSituacao(DiscenteSituacao discenteSituacao) {
		this.discenteSituacao = discenteSituacao;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}

	public Date getData() {
		return data;
	}

	public void setData(Date data) {
		this.data = data;
	}

	public Discente getDiscente() {
		return discente;
	}

	public void setDiscente(Discente discente) {
		this.discente = discente;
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

	public String getDsEvidenciaAlteracao() {
		return dsEvidenciaAlteracao;
	}

	public void setDsEvidenciaAlteracao(String dsEvidenciaAlteracao) {
		this.dsEvidenciaAlteracao = dsEvidenciaAlteracao;
	}
	
	public boolean isEntrada(){
		if(!ValidatorUtil.isEmpty(discenteSituacao) && discenteSituacao.getCodigoValor().equals(DiscenteSituacao.COD_ENTRADA))
			return true;
		else
			return false;
	}
	
	public boolean isInvariancia(){
		if(!ValidatorUtil.isEmpty(discenteSituacao) && discenteSituacao.getCodigoValor().equals(DiscenteSituacao.COD_INVARIANCIA))
			return true;
		else
			return false;
	}
	
	public boolean isSaida(){
		if(!ValidatorUtil.isEmpty(discenteSituacao) && discenteSituacao.getCodigoValor().equals(DiscenteSituacao.COD_SAIDA))
			return true;
		else
			return false;
	}

	public long getIdSituacaoLegado() {
		return idSituacaoLegado;
	}

	public void setIdSituacaoLegado(long idSituacaoLegado) {
		this.idSituacaoLegado = idSituacaoLegado;
	}

	public boolean validaDataEntrePeriodos(Date DataInicial, Date dataFinal){
		return CalendarUtil.isContidoPeriodoAno(data, DataInicial, dataFinal);
	}
}
