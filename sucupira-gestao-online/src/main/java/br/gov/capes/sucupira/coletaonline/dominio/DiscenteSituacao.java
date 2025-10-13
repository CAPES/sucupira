package br.gov.capes.sucupira.coletaonline.dominio;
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
import br.gov.capes.corporativo.dominio.GrauAcademico;

/**
 * Entidade que representa a situação do Discente
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="TP_SITUACAO_DISCENTE", schema="ppg_online")
public class DiscenteSituacao implements PersistDBLog,Comparable<DiscenteSituacao> {

	/** Indica as possíveis situação do Discente */
	public static final long MATRICULADO = 1;
	public static final long TITULADO = 2;
	public static final long DESLIGADO = 3;
	public static final long ABANDONADO = 4;
	public static final long MUDANCA_SEM_DEFESA = 5;
	public static final long MUDANCA_COM_DEFESA = 6;
	
	public static final Character CHAR_MATRICULADO = 'M';
	public static final Character CHAR_TITULADO = 'T';
	public static final Character CHAR_DESLIGADO_ABANDONOU = 'D';
	
	public static final Character COD_ENTRADA = '+';
	public static final Character COD_SAIDA = '-';
	public static final Character COD_INVARIANCIA = '=';
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_TP_SITUACAO_DISCENTE", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_TP_DISCENTE_SITUACAO")
	private long id;

	/** Indica a sigla da situação de Discente */
	@Column(name="SG_TP_DISCENTE_SITUACAO")
	private String sigla;

	/** Indica a denominação da situação de Discente */
	@Column(name="NM_TP_DISCENTE_SITUACAO")
	private String denominacao;
	
	/** Indica a descrição da situação de Discente */
	@Column(name="DS_TP_DISCENTE_SITUACAO")
	private String descricao;
	
	/** Indica a data de início da vigência do Discente */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_INICIO")
	private Date dataInicio;
	
	/** Indica a data de fim da vigência do Discente */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_FIM")
	private Date dataFim;
	
	/** Indica que uma situação é especifíca para o nível */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_grau_academico")
	private GrauAcademico grauAcademico;
	
	/** Indica se a situação representa uma entrada, saída ou invariância */
	@Column(name="cd_valor")
	private Character codigoValor;
	
	/** Indica se a vinculação desse status está associada a um trabalho de conclusão */
	@Column(name="in_trabalho_associado")
	private boolean inPossuiTrabalhoAssociado;
	
	/** Indica se o status significa a matrícula do discente no curso */
	@Column(name="in_associado_matricula")
	private boolean inAssociadoMatricula;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Construtor padrão
	 */
	public DiscenteSituacao(){
		
	}
	
	public DiscenteSituacao(long id){
		this.id = id;
	}

	public String getDsCodigoValor(){
		return TipoCodigoDiscenteSituacao.getDenominacaoById(codigoValor);
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getSigla() {
		return sigla;
	}

	public void setSigla(String sigla) {
		this.sigla = sigla;
	}

	public String getDenominacao() {
		return denominacao;
	}

	public void setDenominacao(String denominacao) {
		this.denominacao = denominacao;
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

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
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

	public Character getCodigoValor() {
		return codigoValor;
	}

	public void setCodigoValor(Character codigoValor) {
		this.codigoValor = codigoValor;
	}

	public boolean isInPossuiTrabalhoAssociado() {
		return inPossuiTrabalhoAssociado;
	}

	public void setInPossuiTrabalhoAssociado(boolean inPossuiTrabalhoAssociado) {
		this.inPossuiTrabalhoAssociado = inPossuiTrabalhoAssociado;
	}

	public boolean isInAssociadoMatricula() {
		return inAssociadoMatricula;
	}

	public void setInAssociadoMatricula(boolean inAssociadoMatricula) {
		this.inAssociadoMatricula = inAssociadoMatricula;
	}
	
	public boolean isMatriculado(){
		return this.id == MATRICULADO;
	}
	
	public boolean isTitulado(){
		return this.id == TITULADO;
	}
	
	public boolean isAbandonado(){
		return this.id == ABANDONADO;
	}
	
	public boolean isDesligado(){
		return this.id == DESLIGADO;
	}
	
	public boolean isMudancaSemDefesa(){
		return this.id == MUDANCA_SEM_DEFESA;
	}
	
	public boolean isMudancaComDefesa(){
		return this.id == MUDANCA_COM_DEFESA;
	}
	
	public boolean isSaida() {
		return codigoValor != null && codigoValor.equals(COD_SAIDA);
	}
	
	public boolean isEntrada() {
		return codigoValor != null && codigoValor.equals(COD_ENTRADA);
	}
	
	public boolean isInvariancia() {
		return codigoValor != null && codigoValor.equals(COD_INVARIANCIA);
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
		DiscenteSituacao other = (DiscenteSituacao) obj;
		if (id != other.id)
			return false;
		return true;
	}

	@Override
	public int compareTo(DiscenteSituacao o) {
		if(o != null){
			
			Long id1 = new Long(this.id);
			Long id2 = new Long(o.getId());
			
			return id1.compareTo(id2);
			
		}
		else return 0;
	}

	public GrauAcademico getGrauAcademico() {
		return grauAcademico;
	}

	public void setGrauAcademico(GrauAcademico grauAcademico) {
		this.grauAcademico = grauAcademico;
	}
	
}
