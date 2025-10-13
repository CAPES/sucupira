package br.gov.capes.sucupira.coletaonline.dominio;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.Date;
import java.util.List;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.ProgramaCapes;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;

/**
 * Entidade que representa o programa financiador
 * 
 * @author Thiago Adelino
 *
 */
@Entity
@Table(name="agencia_fomento_programa", schema="ppg_online")
public class ProgramaFinanciador implements PersistDBLog {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.SQ_AGENCIA_FOMENTO_PROGRAMA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_programa_financiador")
	private long id;

	/** Representa as informações do financiador */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_agencia_fomento")
	private Financiador financiador;

	/** Representa o programa de pós-graduação */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Representa um programa CAPES */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa_capes")
	private ProgramaCapes programaCapes;
	
	/** Representa um programa de fomento externo */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa_externo")
	private ProgramaFomentoExterno programaExterno; 
	
	/** Indica a data de início do programa financiador */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dt_inicio")
	private Date dtInicio;
	
	/** Indica a data de fom do programa financiador */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dt_fim")
	private Date dtFim;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Transient que representa o identificador do programa de fomento */
	@Transient
	private long idProgramaFomento;
	
	/** Transient que representa uma lista dos programas de fomento */
	@Transient
	private List<String> programasFomento;
	
	/**
	 * Construtor padrão
	 */
	public ProgramaFinanciador(){
		financiador = new Financiador();
		programa = new Programa();
	}

	/**
	 * Método que retorna a descrição concatenada com o nome do programa de fomento
	 * 
	 * @return
	 */
	public String getDescricaoFinanciadorProgramaFomento(){
		String retorno = "";
		if(!ValidatorUtil.isEmpty(financiador.getPapelPessoa().getPessoa().getNmPessoa()))
			retorno += financiador.getPapelPessoa().getPessoa().getNmPessoa() + " - ";
		if(!ValidatorUtil.isEmpty(programaExterno))
			retorno += " (" + programaExterno.getNmProgramaExterno() + ")";
		if(!ValidatorUtil.isEmpty(programaCapes))
			retorno += " (" + programaCapes.getNmProgramaCapes() + ")";
		return retorno;
	}
	
	/**
	 * Métoro que retorna o nome do programa de Fomeneto
	 * 
	 * @return
	 */
	public String getNomeProgramaFomento(){
		if(!isEmpty(programaCapes))
			return programaCapes.getNmProgramaCapes();
		else if(!isEmpty(programaExterno))
			return programaExterno.getNmProgramaExterno();
		
		return "Não informado.";
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Financiador getFinanciador() {
		return financiador;
	}

	public void setFinanciador(Financiador financiador) {
		this.financiador = financiador;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public ProgramaCapes getProgramaCapes() {
		return programaCapes;
	}

	public void setProgramaCapes(ProgramaCapes programaCapes) {
		this.programaCapes = programaCapes;
	}

	public ProgramaFomentoExterno getProgramaExterno() {
		return programaExterno;
	}

	public void setProgramaExterno(ProgramaFomentoExterno programaExterno) {
		this.programaExterno = programaExterno;
	}

	public Date getDtInicio() {
		return dtInicio;
	}

	public void setDtInicio(Date dtInicio) {
		this.dtInicio = dtInicio;
	}

	public Date getDtFim() {
		return dtFim;
	}

	public void setDtFim(Date dtFim) {
		this.dtFim = dtFim;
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

	public List<String> getProgramasFomento() {
		return programasFomento;
	}

	public void setProgramasFomento(List<String> programasFomento) {
		this.programasFomento = programasFomento;
	}
	
	/**
	 * Recupera os Prgramas de Fomento de forma formatada
	 * 
	 * @return
	 */
	public String getProgramasFomentoFormatado(){
		StringBuffer nomes = new StringBuffer();
		List<String> pfs = getProgramasFomento();
		if (pfs != null){
			for (String str : pfs){
				nomes.append(str);
				nomes.append(", ");
			}
			nomes.delete(nomes.length()-2, nomes.length()-1);
		}
		return nomes.toString();
	}
	
	@Override
	public int hashCode(){
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	@Override
	public boolean equals(Object obj){
		if(obj == null)
			return false;
		
		if(obj instanceof ProgramaFinanciador){
			if(this.getId() != 0)
				return ((ProgramaFinanciador)obj).getId() == this.getId();
		}
		return false;
	}

	public long getIdProgramaFomento() {
		return idProgramaFomento;
	}

	public void setIdProgramaFomento(long idProgramaFomento) {
		this.idProgramaFomento = idProgramaFomento;
	}
	
}