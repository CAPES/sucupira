package br.gov.capes.discentelegado.dominio;

import java.util.Date;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;

/**
 * Classe usada na sincronização do Discente no Sucupira com a pessoa do sac no legado
 * 
 * @author Jusabe Samuel
 *
 */
/*@Table(name="PESS_BOLSA", schema="SAC_LEGADO")*/
public class PessoaBolsaLegado implements PersistDB{
	
	public static final Character FOLHA_ABERTA = 'S';
	
	/** Representa a situação da bolsa de iniciação científica */
	public static final Character CANCELADA = 'X';
	public static final Character SUSPENSA = 'S'; 
	public static final Character CADASTRADA = 'C'; 
	public static final Character A_LIBERAR = 'L'; 
	public static final Character ATIVA = 'A';
	
	/** Representa o nível acadêmico */
	public static final long NIVEL_MESTRADO = 4;
	public static final long NIVEL_MESTRADO_PROF = 9;
	public static final long NIVEL_DOUTORADO = 1;
	public static final long NIVEL_POS_DOC = 19;
	

	/** Identificador da entidade */
	/*@Column(name="idbolsa")*/
	private long id;
	
	/** Rerpresenta a data de início de vigência da bolsa */
	/*@Column(name="iniciobolsa")*/
	private Date inicioBolsa;
	
	/** Representa a data do fim de vigência da bolsa */
	/*@Column(name="fimbolsa")*/
	private Date fimBolsa;
	
	/** Indica a situação em que se encontra a bolsa de iniciação científica */
	/*@Column(name="situacao")*/
	private Character situacao;
	
	/** Indica a data de realização da consulta da situação da bolsa */
	/*@Column(name="datasituacao")*/
	private Date dataSituacao;
	
	/** Representa o identificador de nível da bolsa */
	/*@Column(name="idnivelbolsa")*/
	private long idNivelBolsa;
	
	/** Representa o identificador do beneficiado pela bolsa */
	/*@Column(name="idbeneficiado")*/
	private long idBeneficiado;
	
	/** Representa o relacionamento pessoa */
	/*@Column(name="idrelacionamento")*/
	private RelacionamentoPessoa relacionamento;
	
	/** Representa o programa de pós-graduação */
	/*@Column(name="idprogramaies")*/
	private long programa;
	
	/** Representa a Instituição de Ensino associada ao beneficiado com a bolsa */
	/*@Column(name="idprogramaies")*/
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Representa o período de utilização da bolsa em meses */
	/*@Column(name="tempoutilizadomeses")*/
	private int tempoUtilizadoMeses;
	
	/** Data e hora da última alteraçã */
	/*@Column(name="dataultalteracao")*/
	private Date dataUltAlteracao;
	
	/** Usuário que realizou a última alteração */
	/*@Column(name="usuarioultalteracao")*/
	private String usuarioUltAlteracao;
	
	/** Representa a sigla do nome de uma instituição de ensino */
	private String sgIes;
	
	/** Identificador do programa sendo da Capes */
	/*@Column(name="idprogramacapes")*/
	private long idProgramaCapes;
	
	/** Representa o nome do programa sendo da Capes*/
	private String nmProgramCapes;
	
	/** Representa a sigla do nome do programa sendo da Capes */
	private String sgProgramCapes;
	
	/** Indica se é bolsa declaratória */
	private boolean declaratoria;
	
	private int indexColecao;
	
	/**
	 * Método responsável por retornar a situação atual da bolsa 
	 * 
	 * @return
	 */
	public String getDsSituacao(){
		if(this.situacao == null)
			return "";
		
		if(isSuspensa())
			return "SUSPENSA";
		else if(isCancelada())
			return "CANCELADA";
		else if(isCadastrada())
			return "CADASTRADA";
		else if(isAtiva())
			return "ATIVA";
		else if(isALiberar())
			return "A LIBERAR";
		
		return "";
	}
	
	/**
	 * Retorna a descrição do nivel da bolsa
	 * @return
	 */
	public String getDsNivelBolsa(){
		if(this.idNivelBolsa == 0)
			return "";
		
		if(idNivelBolsa == NIVEL_MESTRADO)
			return "Mestrado Acadêmico";
		else if(idNivelBolsa == NIVEL_MESTRADO_PROF)
			return "Mestrado Profissional";
		else if(idNivelBolsa == NIVEL_DOUTORADO)
			return "Doutorado";
		else if(idNivelBolsa == NIVEL_POS_DOC)
			return "Pós-Doc";
		
		return "";
	}
	
	/**
	 * Retorna o nível da bolsa baseado no grau acadêmico
	 * 
	 * @param idGrauAcademico
	 * @return
	 */
	public static long getIdNivelBolsaByNivelAcademico(long idGrauAcademico){
		
		if(idGrauAcademico == GrauAcademico.DOUTORADO)
			return NIVEL_DOUTORADO;
		else if(idGrauAcademico == GrauAcademico.MESTRADO_ACADEMICO)
			return NIVEL_MESTRADO;
		else if(idGrauAcademico == GrauAcademico.MESTRADO_PROFISSIONAL)
			return NIVEL_MESTRADO_PROF;
		else if(idGrauAcademico == GrauAcademico.POS_DOC)
			return NIVEL_POS_DOC;
		
		return 0;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Date getInicioBolsa() {
		return inicioBolsa;
	}

	public void setInicioBolsa(Date inicioBolsa) {
		this.inicioBolsa = inicioBolsa;
	}

	public Date getFimBolsa() {
		return fimBolsa;
	}

	public void setFimBolsa(Date fimBolsa) {
		this.fimBolsa = fimBolsa;
	}

	public Character getSituacao() {
		return situacao;
	}

	public void setSituacao(Character situacao) {
		this.situacao = situacao;
	}

	public long getIdBeneficiado() {
		return idBeneficiado;
	}

	public void setIdBeneficiado(long idBeneficiado) {
		this.idBeneficiado = idBeneficiado;
	}

	public String getNmProgramCapes() {
		return nmProgramCapes;
	}

	public void setNmProgramCapes(String nmProgramCapes) {
		this.nmProgramCapes = nmProgramCapes;
	}

	public String getSgProgramCapes() {
		return sgProgramCapes;
	}

	public void setSgProgramCapes(String sgProgramCapes) {
		this.sgProgramCapes = sgProgramCapes;
	}

	public String getSgIes() {
		return sgIes;
	}

	public void setSgIes(String sgIes) {
		this.sgIes = sgIes;
	}
	
	public boolean isCancelada(){
		return this.situacao.equals(CANCELADA);
	}
	
	public boolean isSuspensa(){
		return this.situacao.equals(SUSPENSA);
	}
	
	public boolean isCadastrada(){
		return this.situacao.equals(CADASTRADA);
	}
	
	public boolean isALiberar(){
		return this.situacao.equals(A_LIBERAR);
	}
	
	public boolean isAtiva(){
		return this.situacao.equals(ATIVA);
	}

	public int getTempoUtilizadoMeses() {
		return tempoUtilizadoMeses;
	}

	public void setTempoUtilizadoMeses(int tempoUtilizadoMeses) {
		this.tempoUtilizadoMeses = tempoUtilizadoMeses;
	}

	public Date getDataUltAlteracao() {
		return dataUltAlteracao;
	}

	public void setDataUltAlteracao(Date dataUltAlteracao) {
		this.dataUltAlteracao = dataUltAlteracao;
	}

	public String getUsuarioUltAlteracao() {
		return usuarioUltAlteracao;
	}

	public void setUsuarioUltAlteracao(String usuarioUltAlteracao) {
		this.usuarioUltAlteracao = usuarioUltAlteracao;
	}

	public Date getDataSituacao() {
		return dataSituacao;
	}

	public void setDataSituacao(Date dataSituacao) {
		this.dataSituacao = dataSituacao;
	}

	public RelacionamentoPessoa getRelacionamento() {
		return relacionamento;
	}

	public void setRelacionamento(RelacionamentoPessoa relacionamento) {
		this.relacionamento = relacionamento;
	}

	public long getPrograma() {
		return programa;
	}

	public void setPrograma(long programa) {
		this.programa = programa;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public int getIndexColecao() {
		return indexColecao;
	}

	public void setIndexColecao(int indexColecao) {
		this.indexColecao = indexColecao;
	}

	public long getIdNivelBolsa() {
		return idNivelBolsa;
	}

	public void setIdNivelBolsa(long idNivelBolsa) {
		this.idNivelBolsa = idNivelBolsa;
	}

	public boolean isDeclaratoria() {
		return declaratoria;
	}

	public void setDeclaratoria(boolean declaratoria) {
		this.declaratoria = declaratoria;
	}

	public long getIdProgramaCapes() {
		return idProgramaCapes;
	}

	public void setIdProgramaCapes(long idProgramaCapes) {
		this.idProgramaCapes = idProgramaCapes;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof PessoaBolsaLegado){
			if(this.getId() != 0)
				return ((PessoaBolsaLegado)obj).getId() == this.getId();
		}
		return false;
	}
	
}
