package br.gov.capes.corporativo.dominio;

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

import org.hibernate.annotations.Immutable;
import org.joda.time.LocalDate;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.cadastropessoas.modelo.RegimeTrabalho;
import br.gov.capes.cadastropessoas.modelo.Relacionamento;

/**
 * Entidade que representa o Vínculo de Emprego
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="vinculo_emprego", schema="corporativo")
@Immutable
public class VinculoEmprego implements PersistDB, DominioServicoPessoa<br.gov.capes.cadastropessoas.modelo.VinculoEmprego> {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.SQ_VINCULO_EMPREGO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_VINCULO_EMPREGO")
	private long id;
	
	/** Data de início do vínculo */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_ADMISSAO")
	private Date dataInicio;
	
	/** Data de fim do vínculo */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_DESLIGAMENTO")
	private Date dataFim;
	
	/** Indica a carga horária semanal */
	@Column(name="CD_CARGA_HORARIA")
	private String cargaHorariaSemanal;

	/** Indica se o Docente é professor substituto */
	@Column(name="IN_PROFESSOR_SUBSTITUTO",columnDefinition="char")
	private char inProfessorSubstituto;
	
	/** Indica se é servidor público */
	@Column(name="IN_SERVIDOR_PUBLICO",columnDefinition="char")
	private char inServidorPublico;
	
	/** Indica se o servidor está ativo */
	@Column(name="IN_SERVIDOR_ATIVO",columnDefinition="char")
	private char inServidorAtivo;
	
	/** Indica o tipo de vínculo */
	@Column(name="TP_VINCULO",columnDefinition="char")
	private Character tipoVinculo;
	
	/** Indica o tipo de regime de trabalho */
	@Column(name="TP_REGIME_TRABALHO",columnDefinition="char")
	private Character tipoRegimeTrabalho;
	
	/** Associa o relacionamento pessoa ao vínculo de emprego */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_relacionamento")
	private RelacionamentoPessoa relacionamentoPessoa;
	
	/** Representa o programa de pós-graduação */
	@Column(name="id_programa_snpg")
	private Long idPrograma;
	
	public VinculoEmprego(){
		
	}
	
	public VinculoEmprego(long id){
		this.id = id;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	/**
	 * Retorna o tipo de vínculo de emprego
	 * 
	 * @return
	 */
	public String getDsTipoVinculo(){
		if(tipoVinculo == null)
			tipoVinculo = TipoVinculo.NENHUM.getId();
		
		return TipoVinculo.getDenominacaoById(tipoVinculo);
	}
	
	/**
	 * Retorna o tipo de regime de trabalho
	 * 
	 * @return
	 */
	public String getDsTipoRegimeTrabalho(){
		if(tipoRegimeTrabalho == null)
			return "";
		
		return TipoRegimeTrabalho.getDenominacaoById(tipoRegimeTrabalho);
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

	public String getCargaHorariaSemanal() {
		return cargaHorariaSemanal;
	}

	public void setCargaHorariaSemanal(String cargaHorariaSemanal) {
		this.cargaHorariaSemanal = cargaHorariaSemanal;
	}

	public Character getTipoVinculo() {
		return tipoVinculo;
	}

	public void setTipoVinculo(Character tipoVinculo) {
		this.tipoVinculo = tipoVinculo;
	}

	public char getInServidorPublico() {
		return inServidorPublico;
	}

	public void setInServidorPublico(char inServidorPublico) {
		this.inServidorPublico = inServidorPublico;
	}

	public char getInServidorAtivo() {
		return inServidorAtivo;
	}

	public void setInServidorAtivo(char inServidorAtivo) {
		this.inServidorAtivo = inServidorAtivo;
	}

	public char getInProfessorSubstituto() {
		return inProfessorSubstituto;
	}

	public void setInProfessorSubstituto(char inProfessorSubstituto) {
		this.inProfessorSubstituto = inProfessorSubstituto;
	}

	public Character getTipoRegimeTrabalho() {
		return tipoRegimeTrabalho;
	}

	public void setTipoRegimeTrabalho(Character tipoRegimeTrabalho) {
		this.tipoRegimeTrabalho = tipoRegimeTrabalho;
	}

	public RelacionamentoPessoa getRelacionamentoPessoa() {
		return relacionamentoPessoa;
	}

	public void setRelacionamentoPessoa(RelacionamentoPessoa relacionamentoPessoa) {
		this.relacionamentoPessoa = relacionamentoPessoa;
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
		
		if(obj instanceof VinculoEmprego){
			if(this.getId() != 0)
				return ((VinculoEmprego)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		return null;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		
	}

	@Override
	public Date getDhUltimaAlteracao() {
		return null;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		
	}

	@Override
	public void dtoToDominio(br.gov.capes.cadastropessoas.modelo.VinculoEmprego dto) {
		
		if(dto.getId() != null)
			this.setId(dto.getId());
		
		this.setCargaHorariaSemanal(dto.getCargaHoraria());
		
		if(dto.getDataDesligamento() != null)
			this.setDataFim(dto.getDataDesligamento().toDate());
		if(dto.getDataAdmissao() != null)
			this.setDataInicio(dto.getDataAdmissao().toDate());
		
		
		this.setInProfessorSubstituto(dto.getProfessorSubstituto() ? 'S' : 'N');
		this.setInServidorAtivo(dto.getServidorAtivo() ? 'S' : 'N');
		this.setInServidorPublico(dto.getServidorPublico() ? 'S' : 'N');
		
		if(dto.getRelacionamento() != null){
			this.setRelacionamentoPessoa(new RelacionamentoPessoa());
			this.getRelacionamentoPessoa().dtoToDominio(dto.getRelacionamento());
		}
		
		if(dto.getRegimeTrabalho() != null)
			this.setTipoRegimeTrabalho(dto.getRegimeTrabalho().getCodigo().charAt(0));
		if(dto.getTipoVinculo() != null)
			this.setTipoVinculo(dto.getTipoVinculo().getCodigo().charAt(0));
		
		if(dto.getIdProgramaSnpg() != null){
			this.setIdPrograma(dto.getIdProgramaSnpg());
		}
	}

	@Override
	public void dominioToDto(
			br.gov.capes.cadastropessoas.modelo.VinculoEmprego dto) {
		if(this.getId() != 0)
			dto.setId(this.getId());
		
		//Carga Horária		
		dto.setCargaHoraria(this.getCargaHorariaSemanal());		
		
		if(this.getDataInicio() != null)
			dto.setDataAdmissao(LocalDate.fromDateFields(this.getDataInicio()));
		if(this.getDataFim() != null)
			dto.setDataDesligamento(LocalDate.fromDateFields(this.getDataFim()));
		
		if (this.getTipoRegimeTrabalho() != null) {
			
			if(this.getTipoRegimeTrabalho() == '1') {
				dto.setRegimeTrabalho(RegimeTrabalho.INTEGRAL);
			}
			if(this.getTipoRegimeTrabalho() == '2') {
				dto.setRegimeTrabalho(RegimeTrabalho.PARCIAL);
			}
			if(this.getTipoRegimeTrabalho() == '3') {
				dto.setRegimeTrabalho(RegimeTrabalho.DEDICACAO_PLENA);
			}
		}

		if(this.getTipoVinculo() != null  ) {
			if(this.getTipoVinculo() == '1')
				dto.setTipoVinculo(br.gov.capes.cadastropessoas.modelo.TipoVinculo.CLT);
			if(this.getTipoVinculo() == '2')
				dto.setTipoVinculo(br.gov.capes.cadastropessoas.modelo.TipoVinculo.RJU);
			if(this.getTipoVinculo() == '3')
				dto.setTipoVinculo(br.gov.capes.cadastropessoas.modelo.TipoVinculo.TEMPORARIO);
			if(this.getTipoVinculo() == '4')
				dto.setTipoVinculo(br.gov.capes.cadastropessoas.modelo.TipoVinculo.CONTRATO_PRAZO_DETERMINADO);
			if(this.getTipoVinculo() == '5')
				dto.setTipoVinculo(br.gov.capes.cadastropessoas.modelo.TipoVinculo.NENHUM);
		}
		
		
		dto.setProfessorSubstituto(this.getInProfessorSubstituto() == 'S');
		
		dto.setServidorAtivo(this.getInServidorAtivo() == 'S');
		
		dto.setServidorPublico(this.getInServidorPublico() == 'S');
		
		if(this.getRelacionamentoPessoa() != null){
			dto.setRelacionamento(new Relacionamento());
			this.getRelacionamentoPessoa().dominioToDto(dto.getRelacionamento());
		}
		
		if(this.getIdPrograma() != null)
			dto.setIdProgramaSnpg(this.getIdPrograma());
	}
	
	public boolean isRegimeTrabalhoParcial() {
		return tipoRegimeTrabalho != null && tipoRegimeTrabalho.equals("2".charAt(0));
	}

	public Long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(Long idPrograma) {
		this.idPrograma = idPrograma;
	}

}