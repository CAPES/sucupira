package br.gov.capes.discentelegado.dominio;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import br.gov.capes.scpb.webservice.BolsaCnpq;
import br.gov.capes.scpb.webservice.BolsaDeclaratoria;
import br.gov.capes.scpb.webservice.BolsaExteriorLegado;
import br.gov.capes.scpb.webservice.BolsaSac;
import br.gov.capes.scpb.webservice.BolsaSacLegado;
import br.gov.capes.scpb.webservice.BolsaScba;
import br.gov.capes.scpb.webservice.BolsaSgbCapes;
import br.gov.capes.scpb.webservice.BolsaSgbFnde;
import br.gov.capes.scpb.webservice.PagamentoCnpq;
import br.gov.capes.scpb.webservice.PagamentoSac;
import br.gov.capes.scpb.webservice.PagamentoSacExterior;
import br.gov.capes.scpb.webservice.PagamentoSacLegado;
import br.gov.capes.scpb.webservice.PagamentoScba;
import br.gov.capes.scpb.webservice.PagamentoSgb;

/**
 * Classe usada na sincronização do discente no Sucupira com o discente no legado
 * 
 * @author Jusabe Samuel
 * 
 */

/*@Table(name="pess_discente", schema="DISCENTE_LEGADO")*/
public class DiscenteLegado implements Serializable{

	/** Identificador da entidade */
	/*@Column(name="iddiscente")*/
	private long id;
	
	/** Identificador de relacionamento em associado ao Discente */
	/*@Column(name="idrelacionamento")*/
	private long idRelacionamento;
	
	/** Identificador do programa de pós-graduação */
	/*@Column(name="idprogramaies")*/
	private long  idPrograma;
	
	/** Representa a data de matrícula do Discente */
	/*@Column(name="datamatricula")*/
	private Date dataMatricula;
	
	/** Indica a situação do Discente */
	private DiscenteSituacaoLegado situacao;
	
	/** Representa o nível acadêmico do Discente */
	/*@Column(name="nivel")*/
	private Character nivel;
	
	/** Representa o tipo de curso */
	/*@Column(name="tipocurso")*/
	private Character tipoCurso;
	
	/** Representa a situação do tipo de estágio */
	/*@Column(name="estagio")*/
	private Character estagio;
	
	/** Indica o vínculo empregatício do Discente */
	/*@Column(name="vinculoempregaticio")*/
	private Character vinculoEmpregaticio;
	
	/** Representa a data de previsão de conclusão de curso */
	/*@Column(name="previsaoconclusao")*/
	private Date previsaoConclusao;
	
	/** Data e hora da última alteração */
	/*@Column(name="dataultalteracao")*/
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	/*@Column(name="usuarioultalteracao")*/
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa a versão */
	/*@Column(name="versao")*/
	private long versao;
	
	/** Pode representar o número do chamado, número do sparq ou uma pequena 
	 * descrição do problema */
	/*@Column(name="evidenciaalteracao")*/
	private String evidenciaAlteracao;
	
	/** Indica se a situação da bolsa é ativa */
	private PessoaBolsaLegado bolsaAtiva;
	
	private List<BolsaSac> bolsasSac;
	private List<BolsaDeclaratoria> bolsasDeclaratorias;
	private List<BolsaSacLegado> bolsasSacLegado;
	private List<BolsaExteriorLegado> bolsasExteriorLegado;
	private List<BolsaSgbCapes> bolsasSgbCapes;
	private List<BolsaSgbFnde> bolsasSgbFnde;
	private List<BolsaScba> bolsasScba;
	private List<BolsaCnpq> bolsasCnpq;
	
	private List<PagamentoCnpq> pagamentosCnpq;
	private List<PagamentoSac> pagamentosSac;
	private List<PagamentoSacExterior> pagamentosSacExterior;
    private List<PagamentoSacLegado> pagamentosSacLegado;
    private List<PagamentoScba> pagamentosScba;
    private List<PagamentoSgb> pagamentosSgbCapes;
    private List<PagamentoSgb> pagamentosSgbFnde;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdRelacionamento() {
		return idRelacionamento;
	}

	public void setIdRelacionamento(long idRelacionamento) {
		this.idRelacionamento = idRelacionamento;
	}

	public long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public Character getNivel() {
		return nivel;
	}

	public void setNivel(Character nivel) {
		this.nivel = nivel;
	}

	public Character getTipoCurso() {
		return tipoCurso;
	}

	public void setTipoCurso(Character tipoCurso) {
		this.tipoCurso = tipoCurso;
	}

	public Character getEstagio() {
		return estagio;
	}

	public void setEstagio(Character estagio) {
		this.estagio = estagio;
	}

	public Character getVinculoEmpregaticio() {
		return vinculoEmpregaticio;
	}

	public void setVinculoEmpregaticio(Character vinculoEmpregaticio) {
		this.vinculoEmpregaticio = vinculoEmpregaticio;
	}

	public Date getPrevisaoConclusao() {
		return previsaoConclusao;
	}

	public void setPrevisaoConclusao(Date previsaoConclusao) {
		this.previsaoConclusao = previsaoConclusao;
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

	public long getVersao() {
		return versao;
	}

	public void setVersao(long versao) {
		this.versao = versao;
	}

	public String getEvidenciaAlteracao() {
		return evidenciaAlteracao;
	}

	public void setEvidenciaAlteracao(String evidenciaAlteracao) {
		this.evidenciaAlteracao = evidenciaAlteracao;
	}

	public Date getDataMatricula() {
		return dataMatricula;
	}

	public void setDataMatricula(Date dataMatricula) {
		this.dataMatricula = dataMatricula;
	}

	public DiscenteSituacaoLegado getSituacao() {
		return situacao;
	}

	public void setSituacao(DiscenteSituacaoLegado situacao) {
		this.situacao = situacao;
	}

	public PessoaBolsaLegado getBolsaAtiva() {
		return bolsaAtiva;
	}

	public void setBolsaAtiva(PessoaBolsaLegado bolsaAtiva) {
		this.bolsaAtiva = bolsaAtiva;
	}

	public List<BolsaSac> getBolsasSac() {
		return bolsasSac;
	}

	public void setBolsasSac(List<BolsaSac> bolsasSac) {
		this.bolsasSac = bolsasSac;
	}

	public List<BolsaDeclaratoria> getBolsasDeclaratorias() {
		return bolsasDeclaratorias;
	}

	public void setBolsasDeclaratorias(List<BolsaDeclaratoria> bolsasDeclaratorias) {
		this.bolsasDeclaratorias = bolsasDeclaratorias;
	}

	public List<BolsaSacLegado> getBolsasSacLegado() {
		return bolsasSacLegado;
	}

	public void setBolsasSacLegado(List<BolsaSacLegado> bolsasSacLegado) {
		this.bolsasSacLegado = bolsasSacLegado;
	}

	public List<BolsaExteriorLegado> getBolsasExteriorLegado() {
		return bolsasExteriorLegado;
	}

	public void setBolsasExteriorLegado(List<BolsaExteriorLegado> bolsasExteriorLegado) {
		this.bolsasExteriorLegado = bolsasExteriorLegado;
	}

	public List<BolsaSgbCapes> getBolsasSgbCapes() {
		return bolsasSgbCapes;
	}

	public void setBolsasSgbCapes(List<BolsaSgbCapes> bolsasSgbCapes) {
		this.bolsasSgbCapes = bolsasSgbCapes;
	}

	public List<BolsaSgbFnde> getBolsasSgbFnde() {
		return bolsasSgbFnde;
	}

	public void setBolsasSgbFnde(List<BolsaSgbFnde> bolsasSgbFnde) {
		this.bolsasSgbFnde = bolsasSgbFnde;
	}

	public List<BolsaScba> getBolsasScba() {
		return bolsasScba;
	}

	public void setBolsasScba(List<BolsaScba> bolsasScba) {
		this.bolsasScba = bolsasScba;
	}

	public List<BolsaCnpq> getBolsasCnpq() {
		return bolsasCnpq;
	}

	public void setBolsasCnpq(List<BolsaCnpq> bolsasCnpq) {
		this.bolsasCnpq = bolsasCnpq;
	}

	public List<PagamentoCnpq> getPagamentosCnpq() {
		return pagamentosCnpq;
	}

	public void setPagamentosCnpq(List<PagamentoCnpq> pagamentosCnpq) {
		this.pagamentosCnpq = pagamentosCnpq;
	}

	public List<PagamentoSac> getPagamentosSac() {
		return pagamentosSac;
	}

	public void setPagamentosSac(List<PagamentoSac> pagamentosSac) {
		this.pagamentosSac = pagamentosSac;
	}

	public List<PagamentoSacExterior> getPagamentosSacExterior() {
		return pagamentosSacExterior;
	}

	public void setPagamentosSacExterior(List<PagamentoSacExterior> pagamentosSacExterior) {
		this.pagamentosSacExterior = pagamentosSacExterior;
	}

	public List<PagamentoSacLegado> getPagamentosSacLegado() {
		return pagamentosSacLegado;
	}

	public void setPagamentosSacLegado(List<PagamentoSacLegado> pagamentosSacLegado) {
		this.pagamentosSacLegado = pagamentosSacLegado;
	}

	public List<PagamentoScba> getPagamentosScba() {
		return pagamentosScba;
	}

	public void setPagamentosScba(List<PagamentoScba> pagamentosScba) {
		this.pagamentosScba = pagamentosScba;
	}

	public List<PagamentoSgb> getPagamentosSgbCapes() {
		return pagamentosSgbCapes;
	}

	public void setPagamentosSgbCapes(List<PagamentoSgb> pagamentosSgbCapes) {
		this.pagamentosSgbCapes = pagamentosSgbCapes;
	}

	public List<PagamentoSgb> getPagamentosSgbFnde() {
		return pagamentosSgbFnde;
	}

	public void setPagamentosSgbFnde(List<PagamentoSgb> pagamentosSgbFnde) {
		this.pagamentosSgbFnde = pagamentosSgbFnde;
	}
	
}