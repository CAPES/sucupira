package br.gov.capes.sucupira.avaliacao.dominio;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

@Entity
@Table(name="RECURSO_AVALIACAO_PROGRAMA",schema="PPG_AVALIACAO")
@PrimaryKeyJoinColumn(name="ID_RECURSO_AVALIACAO_PROGRAMA")
@DiscriminatorValue(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS_STRING)
public class RecursoAvaliacaoPrograma extends Recurso {

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_FICHA_AVALIACAO_PROGRAMA")
	private FichaAvaliacaoPrograma fichaPrograma;
	
	@Column(name="IN_ALTERA_NOTA")
	private boolean alteraNota;
	
	@Column(name="VL_NOTA_RECURSO")
	private long notaRecurso;
	
	@Column(name="IN_DESCREDENCIA_DOUTORADO")
	private boolean descredenciaDoutorado;
	
	@Transient
	private long vlNotaCtcMestrado;

	public RecursoAvaliacaoPrograma() {
	}

	public RecursoAvaliacaoPrograma(Recurso r){
		this.setId(r.getId());
		this.setNumero(r.getNumero());
		this.setAno(r.getAno());
		this.setStatusRecurso(r.getStatusRecurso());
		this.setNumeroProcessoSei(r.getNumeroProcessoSei());
		this.setDataRecurso(r.getDataRecurso());
		this.setTipoAvaliacao(r.getTipoAvaliacao());
		this.setPeriodoAvaliacao(r.getPeriodoAvaliacao());
		this.setParecerComissaoRecurso(r.getParecerComissaoRecurso());
		this.setParecerFinalMerito(r.getParecerFinalMerito());
		this.setDocumentos(r.getDocumentos());
	}
	
	public void inicializaDados(){
		super.inicializaDados();
		fichaPrograma = new FichaAvaliacaoPrograma();
		fichaPrograma.inicializaDados();
	}
	
	public FichaAvaliacaoPrograma getFichaPrograma() {
		return fichaPrograma;
	}

	public void setFichaPrograma(FichaAvaliacaoPrograma fichaPrograma) {
		this.fichaPrograma = fichaPrograma;
	}

	public boolean isAlteraNota() {
		return alteraNota;
	}

	public void setAlteraNota(boolean alteraNota) {
		this.alteraNota = alteraNota;
	}

	public long getNotaRecurso() {
		return notaRecurso;
	}

	public void setNotaRecurso(long notaRecurso) {
		this.notaRecurso = notaRecurso;
	}

	public boolean isDescredenciaDoutorado() {
		return descredenciaDoutorado;
	}

	public void setDescredenciaDoutorado(boolean descredenciaDoutorado) {
		this.descredenciaDoutorado = descredenciaDoutorado;
	}
	
	public FichaAvaliacaoPreenchida getPreenchimentoFicha() {
		if (ValidatorUtil.isNotEmpty(fichaPrograma))
			return fichaPrograma.getPreenchimentoFicha();
		
		return null;
	}

	public AbstractFichaAvaliacao getFichaAvaliacao() {
		return fichaPrograma;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		if(ValidatorUtil.isNotEmpty(fichaPrograma) 
				&& ValidatorUtil.isNotEmpty(fichaPrograma.getPrograma()) 
				&& ValidatorUtil.isNotEmpty(fichaPrograma.getPrograma().getIesPrincipal()))
			return fichaPrograma.getPrograma().getIesPrincipal();
		
		return new InstituicaoEnsino();
	}

	public String getNomePrograma() {
		if(ValidatorUtil.isNotEmpty(fichaPrograma) 
				&& ValidatorUtil.isNotEmpty(fichaPrograma.getPrograma()))
			return fichaPrograma.getPrograma().getDescricao();
		
		return "";
	}
	public String getNomeProgramaSemCodigo(){
		if(ValidatorUtil.isNotEmpty(fichaPrograma)
				&& ValidatorUtil.isNotEmpty(fichaPrograma.getPrograma()))
			return fichaPrograma.getPrograma().getNome();

		return "";

	}
	public String getCodigoPrograma(){
		if(ValidatorUtil.isNotEmpty(fichaPrograma)
				&& ValidatorUtil.isNotEmpty(fichaPrograma.getPrograma()))
			return fichaPrograma.getPrograma().getCodigo();

		return "";

	}
	public ProgramaModalidade getModalidade() {
		if(ValidatorUtil.isNotEmpty(fichaPrograma) 
				&& ValidatorUtil.isNotEmpty(fichaPrograma.getPrograma())
				&& ValidatorUtil.isNotEmpty(fichaPrograma.getPrograma().getModalidade()))
			return fichaPrograma.getPrograma().getModalidade();
		
		return new ProgramaModalidade();
	}

	public AreaAvaliacao getAreaAvaliacao() {
		if(ValidatorUtil.isNotEmpty(fichaPrograma) 
				&& ValidatorUtil.isNotEmpty(fichaPrograma.getPrograma())
				&& ValidatorUtil.isNotEmpty(fichaPrograma.getPrograma().getAreaConhecimento())
				&& ValidatorUtil.isNotEmpty(fichaPrograma.getPrograma().getAreaConhecimento().getAreaAvaliacao()))
			return fichaPrograma.getPrograma().getAreaConhecimento().getAreaAvaliacao();
		
		return new AreaAvaliacao();
	}
	
	@Override
	public int hashCode() {
		return super.hashCode();
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		
		RecursoAvaliacaoPrograma other = (RecursoAvaliacaoPrograma) obj;
		if (super.getId() != other.getId())
			return false;
		return true;
	}

	public long getVlNotaCtcMestrado() {
		return vlNotaCtcMestrado;
	}

	public void setVlNotaCtcMestrado(long vlNotaCtcMestrado) {
		this.vlNotaCtcMestrado = vlNotaCtcMestrado;
	}
}
