package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.comum.ppg_gestao.adapter.dominio.TipoSituacaoAdapter;

/**
 * Esta entidade armazena as diversas situações possíveis que um 
 * programa possa assumir
 * 
 * @author Igor Linnik
 *
 */
@Entity
@Table(name="TP_SITUACAO_CURSO_PROGRAMA",schema="ppg_gestao")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class TipoSituacao implements TipoSituacaoAdapter, Comparable<TipoSituacao> {
	
	public static final long EM_FUNCIONAMENTO = 1;
	public static final String EM_FUNCIONAMENTO_DESC = "EM FUNCIONAMENTO";
	public static final long PROJETO = 2;
	public static final String PROJETO_DESC = "EM PROJETO";
	public static final long DESATIVADO = 3;
	public static final String DESATIVADO_DESC = "DESATIVADO";
	public static final long CADASTRO_EM_ANDAMENTO = 4;
	public static final String CADASTRO_EM_ANDAMENTO_DESC = "CADASTRO EM ANDAMENTO";
	public static final long EM_DESATIVACAO = 5;
	public static final String EM_DESATIVACAO_DESC = "EM DESATIVACAO";
	public static final long PERDA_EFICACIA = 6; 
	public static final String PERDA_EFICACIA_DESC = "PERDA DE EFICÁCIA";
	public static final long SUSPENSAO_TEMPORARIA = 7;
	public static final String SUSPENSAO_TEMPORARIA_DESC = "SUSPENSÃO TEMPORÁRIA";

	private static Map<Long,String> mapa;
	
	static{
		mapa = new HashMap<>();
		mapa.put(EM_FUNCIONAMENTO, EM_FUNCIONAMENTO_DESC);
		mapa.put(PROJETO, PROJETO_DESC);
		mapa.put(DESATIVADO, DESATIVADO_DESC);
		mapa.put(CADASTRO_EM_ANDAMENTO, CADASTRO_EM_ANDAMENTO_DESC);
		mapa.put(EM_DESATIVACAO, EM_DESATIVACAO_DESC);
		mapa.put(PERDA_EFICACIA, PERDA_EFICACIA_DESC);
		mapa.put(SUSPENSAO_TEMPORARIA, SUSPENSAO_TEMPORARIA_DESC);
	}
	
	/** Chave Primária */
	@Id
	@Column(name="ID_TP_SITUACAO_CURSO_PROGRAMA")
	private long id;
	
	/** Armazena o nome da situação do curso */
	@Column(name="NM_TIPO_SITUACAO")
	private String denominacao;

	/** Indica a finalidade da situação */
	@Column(name="IN_FINALIDADE",columnDefinition="char")
	private char finalidade;
	
	/** Indica a visibilidade da situação */
	@Column(name="IN_VISIBILIDADE")
	private boolean visibilidade;
	
	/** Indica a data de início do curso */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_INICIO")
	private Date dataInicio;
	
	/** Indica a data de fim do curso */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_FIM")
	private Date dataFim;
	
	/** Indica o peso de um programa */
	@Column(name="CD_PRECEDENCIA")
	private Integer peso;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public TipoSituacao(){
		
	}
	
	public TipoSituacao(long id){
		this.id = id;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getDenominacao() {
		return denominacao;
	}

	public void setDenominacao(String denominacao) {
		this.denominacao = denominacao;
	}

	public char getFinalidade() {
		return finalidade;
	}

	public void setFinalidade(char finalidade) {
		this.finalidade = finalidade;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof TipoSituacao)
			return ((TipoSituacao)obj).getId() == id;
		
		return false;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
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

	public Integer getPeso() {
		return peso;
	}

	public void setPeso(Integer peso) {
		this.peso = peso;
	}
	
	public boolean isDesativado(){
		return id == DESATIVADO;
	}
	
	public boolean isEmDesativacao(){
		return id == EM_DESATIVACAO;
	}
	
	public boolean isEmDesativacaoOuDesativado(){
		return id == EM_DESATIVACAO || id == DESATIVADO;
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

	public boolean isVisibilidade() {
		return visibilidade;
	}

	public void setVisibilidade(boolean visibilidade) {
		this.visibilidade = visibilidade;
	}

	public static String getDescricaoById(long id){
		return mapa.containsKey(id) ? mapa.get(id) : null;
	}
	
	public boolean isEmProjeto(){
		return id == PROJETO;
	}
	
	public boolean isEmFuncionamento(){
		return id == EM_FUNCIONAMENTO;
	}

	@Override
	public long EM_FUNCIONAMENTO() {
		return EM_FUNCIONAMENTO;
	}

	@Override
	public long PROJETO() {
		return PROJETO;
	}

	@Override
	public long DESATIVADO() {
		return DESATIVADO;
	}

	@Override
	public long CADASTRO_EM_ANDAMENTO() {
		return CADASTRO_EM_ANDAMENTO;
	}

	@Override
	public long EM_DESATIVACAO() {
		return EM_DESATIVACAO;
	}

	@Override
	public int compareTo(TipoSituacao o) {
		return this.denominacao.compareTo(o.getDenominacao());
	}

	@Override
	public boolean isPerdaEficacia() {
		return id == PERDA_EFICACIA;  
	}
	
}