package br.gov.capes.discentelegado.dominio;

import java.io.Serializable;
import java.util.Date;

/**
 * Classe usada na sincronização da situação do Discente no Sucupira com a 
 * situação da bolsa do discente no legado
 * 
 * @author Jusabe Samuel
 *
 */
/*@Table(name="SAC_SITUACAO_BOLSA", schema="SAC_LEGADO")*/
public class SituacaoBolsaLegado implements Serializable{
	
	public static final int MOTIVO_ABANDONADO = 1; 
	public static final int MOTIVO_TITULADO = 2; 
	public static final int MOTIVO_DESLIGADO = 41;

	/** Identificador da situação da bolsa do Discente */
	/*@Column(name="idsituacaobolsa")*/
	private long idSituacaoBolsa;
	
	/** Indica a data da situação da bolsa do Discente */
	/*@Column(name="datasituacaobolsa")*/
	private Date dataSituacaoBolsa;
	
	/** Indica a data de retorno em relação a bolsa de iniciação científica do Discente */
	/*@Column(name="dataretorno")*/
	private Date dataRetorno;
	
	/** Indica uma observação em relação a bolsa */
	/*@Column(name="observacao")*/
	private String observacao;
	
	/** Identificador do motivo da situação da bolsa do Discente */
	/*@Column(name="idmotivosituacao")*/
	private long idMotivoSituacao;
	
	/** Identificado da bolsa de iniciação científica do Discente */
	/*@Column(name="idbolsa")*/
	private long idBolsa;
	
	/** Indica a previsão de retorno do Discente em relação a bolsa */
	/*@Column(name="previsaoretorno")*/
	private Date previsaoRetorno;
	
	/** Data e hora da últma alteração */
	/*@Column(name="dataultalteracao")*/
	private Date dataUltAlteracao;
	
	/** Usuário que realizou a última alteração */
	/*@Column(name="usuarioultalteracao")*/
	private String usuarioUltAlteracao;
	
	/** Indica a versão */
	/*@Column(name="versao")*/
	private long versao;
	
	/** Identificador de arquivo em anexo */
	/*@Column(name="idarquivoanexo")*/
	private long idArquivoAnexo;
	
	/**
	 * Construtor
	 */
	public SituacaoBolsaLegado(){
	}
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param dataSituacaoBolsa
	 * @param observacao
	 * @param idMotivoSituacao
	 * @param idBolsa
	 * @param dataUltAlteracao
	 * @param usuarioUltAlteracao
	 */
	public SituacaoBolsaLegado(	Date dataSituacaoBolsa, String observacao,
								long idMotivoSituacao, long idBolsa, Date dataUltAlteracao,
								String usuarioUltAlteracao) {
		
		this.dataSituacaoBolsa = dataSituacaoBolsa;
		this.observacao = observacao;
		this.idMotivoSituacao = idMotivoSituacao;
		this.idBolsa = idBolsa;
		this.dataUltAlteracao = dataUltAlteracao;
		this.usuarioUltAlteracao = usuarioUltAlteracao;
	}
	
	public long getIdSituacaoBolsa() {
		return idSituacaoBolsa;
	}
	public void setIdSituacaoBolsa(long idSituacaoBolsa) {
		this.idSituacaoBolsa = idSituacaoBolsa;
	}
	public Date getDataSituacaoBolsa() {
		return dataSituacaoBolsa;
	}
	public void setDataSituacaoBolsa(Date dataSituacaoBolsa) {
		this.dataSituacaoBolsa = dataSituacaoBolsa;
	}
	public Date getDataRetorno() {
		return dataRetorno;
	}
	public void setDataRetorno(Date dataRetorno) {
		this.dataRetorno = dataRetorno;
	}
	public String getObservacao() {
		return observacao;
	}
	public void setObservacao(String observacao) {
		this.observacao = observacao;
	}
	public long getIdMotivoSituacao() {
		return idMotivoSituacao;
	}
	public void setIdMotivoSituacao(long idMotivoSituacao) {
		this.idMotivoSituacao = idMotivoSituacao;
	}
	public long getIdBolsa() {
		return idBolsa;
	}
	public void setIdBolsa(long idBolsa) {
		this.idBolsa = idBolsa;
	}
	public Date getPrevisaoRetorno() {
		return previsaoRetorno;
	}
	public void setPrevisaoRetorno(Date previsaoRetorno) {
		this.previsaoRetorno = previsaoRetorno;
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
	public long getVersao() {
		return versao;
	}
	public void setVersao(long versao) {
		this.versao = versao;
	}
	public long getIdArquivoAnexo() {
		return idArquivoAnexo;
	}
	public void setIdArquivoAnexo(long idArquivoAnexo) {
		this.idArquivoAnexo = idArquivoAnexo;
	}
}
