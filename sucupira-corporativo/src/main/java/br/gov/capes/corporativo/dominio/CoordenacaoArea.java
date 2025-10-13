package br.gov.capes.corporativo.dominio;

import java.util.Date;
import java.util.List;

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
import javax.persistence.Transient;

import org.hibernate.annotations.Immutable;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Entidade que armazena o histórico de coordenação de uma Área de Avaliação
 * Possuindo uma data de início e de fim
 * 
 *  @author Mário Melo, Thiago Adelino
 * 
 */
@Entity
@Table(name="coordenacao_area",schema="corporativo")
@Immutable
public class CoordenacaoArea implements PersistDB {
	
	/** Indica os tipos de coordenação de área existentes */
	public final static char TIPO_COORDENADOR = 'C';
	
	public final static char TIPO_ADJUNTO = 'A';
	
	public final static char TIPO_ADJUNTO_PROFISSIONAL = 'F';
	
	public final static char TIPO_PRESIDENTE_CAMARA = 'C';
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.SQ_COORDENACAO_AREA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_coordenacao_area")
	private long id;
	
	/** Área de avaliação */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_area_avaliacao")
	private AreaAvaliacao areaAvaliacao;
	
	/** Relaciona a coordenação de área com a pessoa */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_relacionamento_pessoa", referencedColumnName="id_relacionamento")
	private RelacionamentoPessoa relacionamentoPessoa;
	
	/** Identificador da câmara temática */
	@Column(name="id_camara_tematica")
	private Integer idCamaraTematica;
	
	/** Número da portaria */
	@Column(name="nr_portaria")
	private String nrPortaria;
	
	/** Tipo da área de coordenação */
	@Column(name="tp_coordenacao_area")
	private char tpCoordenacaoArea;
	
	/** Data início da coordenação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dt_inicio_coordenacao")
	private Date dtInicioCoordenacao;
	
	/** Data do fim da coordenação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dt_fim_coordenacao")
	private Date dtFimCoordenacao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Versão */
	@Column(name="nr_versao")
	private Integer nrVersao;
	
	/** Transient que associa uma pessoa física a coordenação de área */
	@Transient
	private PessoaFisica pessoa;
	
	/** Transient que representa as áreas de avaliação */
	@Transient
	private List<AreaAvaliacao> areas;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Integer getIdCamaraTematica() {
		return idCamaraTematica;
	}

	public void setIdCamaraTematica(Integer idCamaraTematica) {
		this.idCamaraTematica = idCamaraTematica;
	}

	public String getNrPortaria() {
		return nrPortaria;
	}

	public void setNrPortaria(String nrPortaria) {
		this.nrPortaria = nrPortaria;
	}

	public char getTpCoordenacaoArea() {
		return tpCoordenacaoArea;
	}

	public void setTpCoordenacaoArea(char tpCoordenacaoArea) {
		this.tpCoordenacaoArea = tpCoordenacaoArea;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Integer getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Integer nrVersao) {
		this.nrVersao = nrVersao;
	}

	public Date getDtFimCoordenacao() {
		return dtFimCoordenacao;
	}

	public void setDtFimCoordenacao(Date dtFimCoordenacao) {
		this.dtFimCoordenacao = dtFimCoordenacao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public Date getDtInicioCoordenacao() {
		return dtInicioCoordenacao;
	}

	public void setDtInicioCoordenacao(Date dtInicioCoordenacao) {
		this.dtInicioCoordenacao = dtInicioCoordenacao;
	}

	public RelacionamentoPessoa getRelacionamentoPessoa() {
		return relacionamentoPessoa;
	}

	public void setRelacionamentoPessoa(RelacionamentoPessoa relacionamentoPessoa) {
		this.relacionamentoPessoa = relacionamentoPessoa;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public PessoaFisica getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaFisica pessoa) {
		this.pessoa = pessoa;
	}
	
	public String getNomeIes(){
		return relacionamentoPessoa.getSuperPapel().getPessoa().getNmPessoa();
	}
	
	public boolean isCoordenaVariasAreas(){
		return ValidatorUtil.isNotEmpty(areas) && areas.size() > 1;
	}

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}
	
	public String getNomeCoordenador(){

		if (ValidatorUtil.isNotEmpty(relacionamentoPessoa) && ValidatorUtil.isNotEmpty(relacionamentoPessoa.getPessoa()))
			return relacionamentoPessoa.getPessoa().getNmPessoa();
				
		return "";
	}
	
	public static String getTituloFuncaoCoordenador(char tipo){
		if (tipo == TIPO_COORDENADOR)
			return "Coordenador de Área";
		if (tipo == TIPO_ADJUNTO)
			return "Coordenador Adjunto de Programas Acadêmicos";
		if (tipo == TIPO_ADJUNTO_PROFISSIONAL)
			return "Coordenador de Programas Profissionais";
		
		return "";
	}
	
	public String getTituloFuncao(){
		return getTituloFuncaoCoordenador(tpCoordenacaoArea);
	}
	
	@Override
	public String toString() {
		
		if (!getNomeCoordenador().trim().isEmpty()){
			if (!getTituloFuncao().trim().isEmpty())
				return getNomeCoordenador() + " ("+getTituloFuncao()+")";
			else
				return getNomeCoordenador();
		}
			
		return "";
	}
}
