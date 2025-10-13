package br.gov.capes.sucupira.avaliacao.dominio;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Table;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

@Entity
@Table(name="RECURSO_AVALIACAO_PROPOSTA",schema="PPG_AVALIACAO")
@PrimaryKeyJoinColumn(name="ID_RECURSO_AVALIACAO_PROPOSTA")
@DiscriminatorValue(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS_STRING)
public class RecursoAvaliacaoProposta extends Recurso {

	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_FICHA_AVALIACAO_PROPOSTA")
	private FichaAvaliacaoProposta fichaProposta;
	
	@Column(name="IN_ALTERA_NOTA_MESTRADO")
	private boolean alteraNotaMestrado;
	
	@Column(name="VL_NOTA_MESTRADO_RECURSO")
	private long notaMestradoRecurso;
	
	@Column(name="IN_ALTERA_NOTA_DOUTORADO")
	private boolean alteraNotaDoutorado;
	
	@Column(name="VL_NOTA_DOUTORADO_RECURSO")
	private long notaDoutoradoRecurso;

	public RecursoAvaliacaoProposta() {
	}

	public RecursoAvaliacaoProposta(Recurso r){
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
	
	@Override
	public void inicializaDados() {
		super.inicializaDados();
		fichaProposta = new FichaAvaliacaoProposta();
		fichaProposta.inicializaDados();
	}
	
	public FichaAvaliacaoProposta getFichaProposta() {
		return fichaProposta;
	}

	public void setFichaProposta(FichaAvaliacaoProposta fichaProposta) {
		this.fichaProposta = fichaProposta;
	}

	public boolean isAlteraNotaMestrado() {
		return alteraNotaMestrado;
	}

	public void setAlteraNotaMestrado(boolean alteraNotaMestrado) {
		this.alteraNotaMestrado = alteraNotaMestrado;
	}

	public long getNotaMestradoRecurso() {
		return notaMestradoRecurso;
	}

	public void setNotaMestradoRecurso(long notaMestradoRecurso) {
		this.notaMestradoRecurso = notaMestradoRecurso;
	}

	public boolean isAlteraNotaDoutorado() {
		return alteraNotaDoutorado;
	}

	public void setAlteraNotaDoutorado(boolean alteraNotaDoutorado) {
		this.alteraNotaDoutorado = alteraNotaDoutorado;
	}

	public long getNotaDoutoradoRecurso() {
		return notaDoutoradoRecurso;
	}

	public void setNotaDoutoradoRecurso(long notaDoutoradoRecurso) {
		this.notaDoutoradoRecurso = notaDoutoradoRecurso;
	}
	
	public FichaAvaliacaoPreenchida getPreenchimentoFicha() {
		if (ValidatorUtil.isNotEmpty(fichaProposta))
			return fichaProposta.getPreenchimentoFicha();
		
		return null;
	}

	public AbstractFichaAvaliacao getFichaAvaliacao() {
		return fichaProposta;
	}
	
	public InstituicaoEnsino getInstituicaoEnsino() {
		if(ValidatorUtil.isNotEmpty(fichaProposta) 
				&& ValidatorUtil.isNotEmpty(fichaProposta.getProposta()) 
				&& ValidatorUtil.isNotEmpty(fichaProposta.getProposta().getIntituicaoEnsino())
				&& ValidatorUtil.isNotEmpty(fichaProposta.getProposta().getIntituicaoEnsino().getInstituicao()))
			return fichaProposta.getProposta().getIntituicaoEnsino().getInstituicao();
		
		return new InstituicaoEnsino();
	}

	public String getNomePrograma() {
		if(ValidatorUtil.isNotEmpty(fichaProposta) 
				&& ValidatorUtil.isNotEmpty(fichaProposta.getProposta()))
			return fichaProposta.getProposta().getDescricaoPrograma();
		
		return "";
	}
	public String getNomeProgramaSemCodigo() {
		if(ValidatorUtil.isNotEmpty(fichaProposta)
				&& ValidatorUtil.isNotEmpty(fichaProposta.getProposta()))
			if(ValidatorUtil.isNotEmpty(fichaProposta.getProposta().getPrograma().getNome()))
				return fichaProposta.getProposta().getPrograma().getNome();
			else return fichaProposta.getProposta().getNomePrograma();

		return "";
	}
	public String geCodigoPrograma() {
		if(ValidatorUtil.isNotEmpty(fichaProposta)
				&& ValidatorUtil.isNotEmpty(fichaProposta.getProposta()))
			return fichaProposta.getProposta().getPrograma().getCodigo();

		return "";
	}

	public ProgramaModalidade getModalidade() {
		if(ValidatorUtil.isNotEmpty(fichaProposta) 
				&& ValidatorUtil.isNotEmpty(fichaProposta.getProposta())
				&& ValidatorUtil.isNotEmpty(fichaProposta.getProposta().getModalidade()))
			return fichaProposta.getProposta().getModalidade();
		
		return new ProgramaModalidade();
	}

	public AreaAvaliacao getAreaAvaliacao() {
		if(ValidatorUtil.isNotEmpty(fichaProposta) 
				&& ValidatorUtil.isNotEmpty(fichaProposta.getProposta())
				&& ValidatorUtil.isNotEmpty(fichaProposta.getProposta().getAreaAvaliacao()))
			return fichaProposta.getProposta().getAreaAvaliacao();
		
		return new AreaAvaliacao();
	}
	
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
		
		RecursoAvaliacaoProposta other = (RecursoAvaliacaoProposta) obj;
		if (super.getId() != other.getId())
			return false;
		return true;
	}
}
