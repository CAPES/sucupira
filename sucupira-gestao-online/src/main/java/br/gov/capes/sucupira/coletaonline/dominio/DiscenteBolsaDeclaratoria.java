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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

@Entity
@Table(name = "DISCENTE_BOLSA_DECLARATORIA", schema="PPG_ONLINE")
public class DiscenteBolsaDeclaratoria implements PersistDBLog {
	
	private static final long serialVersionUID = 1L;
	
	/** Representa a situação da bolsa */
	public static final Character CANCELADA = 'X';
	public static final Character SUSPENSA = 'S'; 
	public static final Character CADASTRADA = 'C'; 
	public static final Character A_LIBERAR = 'L'; 
	public static final Character ATIVA = 'A';

	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_ONLINE.SQ_DISCENTE_BOLSA_DECLARATORIA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name = "ID_DISCENTE_BOLSA_DECLARATORIA")
	private long id;

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name = "ID_DISCENTE")
	private Discente discente;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name = "ID_PROGRAMA_INSTITUICAO_ENSINO")
	private ProgramaInstituicaoEnsino programaIes;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name = "ID_RELACIONAMENTO")
	private RelacionamentoPessoa relacionamento;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name = "ID_PROGRAMA_FINANCIADOR")
	private ProgramaFinanciador programaFinanciador;
	
	@Column(name = "DT_INICIO_BOLSA")
	private Date dtInicioBolsa;
	
	@Column(name = "DT_FIM_BOLSA")
	private Date dtFimBolsa;
	
	@Column(name = "DT_SITUACAO")
	private Date dtSituacaoBolsa;
	
	@Column(name = "CS_SITUACAO_BOLSA")
	private Character situacaoBolsa;
	
	@Column(name = "dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	@Column(name = "DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	public boolean isCancelada(){
		return this.situacaoBolsa.equals(CANCELADA);
	}
	
	public boolean isSuspensa(){
		return this.situacaoBolsa.equals(SUSPENSA);
	}
	
	public boolean isCadastrada(){
		return this.situacaoBolsa.equals(CADASTRADA);
	}
	
	public boolean isALiberar(){
		return this.situacaoBolsa.equals(A_LIBERAR);
	}
	
	public boolean isAtiva(){
		return this.situacaoBolsa.equals(ATIVA);
	}
	
	public String getDescricaoSituacao() {
		if(situacaoBolsa.equals(ATIVA))
			return "ATIVA";
		else if(situacaoBolsa.equals(A_LIBERAR))
			return "A LIBERAR";
		else if(situacaoBolsa.equals(CADASTRADA))
			return "CADASTRADA";
		else if(situacaoBolsa.equals(SUSPENSA))
			return "SUSPENSA";
		else if(situacaoBolsa.equals(CANCELADA))
			return "CANCELADA";
		
		return "";
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Discente getDiscente() {
		return discente;
	}

	public void setDiscente(Discente discente) {
		this.discente = discente;
	}

	public ProgramaInstituicaoEnsino getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ProgramaInstituicaoEnsino programaIes) {
		this.programaIes = programaIes;
	}

	public ProgramaFinanciador getProgramaFinanciador() {
		return programaFinanciador;
	}

	public void setProgramaFinanciador(ProgramaFinanciador programaFinanciador) {
		this.programaFinanciador = programaFinanciador;
	}

	public Date getDtInicioBolsa() {
		return dtInicioBolsa;
	}

	public void setDtInicioBolsa(Date dtInicioBolsa) {
		this.dtInicioBolsa = dtInicioBolsa;
	}

	public Date getDtFimBolsa() {
		return dtFimBolsa;
	}

	public void setDtFimBolsa(Date dtFimBolsa) {
		this.dtFimBolsa = dtFimBolsa;
	}

	public Date getDtSituacaoBolsa() {
		return dtSituacaoBolsa;
	}

	public void setDtSituacaoBolsa(Date dtSituacaoBolsa) {
		this.dtSituacaoBolsa = dtSituacaoBolsa;
	}

	public char getSituacaoBolsa() {
		return situacaoBolsa;
	}

	public void setSituacaoBolsa(char situacaoBolsa) {
		this.situacaoBolsa = situacaoBolsa;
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

	public RelacionamentoPessoa getRelacionamento() {
		return relacionamento;
	}

	public void setRelacionamento(RelacionamentoPessoa relacionamento) {
		this.relacionamento = relacionamento;
	}

}
