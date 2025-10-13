package br.gov.capes.sucupira.coletaonline.dominio;
import java.util.Collection;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;

/**
 * Entidade que relaciona docente e turma
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="docente_turma", schema="ppg_online")
public class DocenteTurma implements PersistDBLog {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_docente_turma", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_docente_turma")
	private long id;
	
	/** Indica a carga horária de ensino do Docente */
	@Column(name="qt_carga_horaria")
	private long cargaHoraria;
	
	/** Indica a turma responsável pelo Docente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_turma")
	private Turma turma;
	
	/** Indica o relacionamento pessoa do Docente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_relacionamento")
	private RelacionamentoPessoa relacionamento;
	
	/** Indica o Discente relacionado ao Docente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_discente")
	private Discente discente;
	
	/** Representa o Docente a ser associado a turma */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_docente")
	private Docente docente;
	
	/** Representa o participante externo associado ao Docente */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_PARTICIPANTE_PPG_IES")
	private ParticipanteProgramaIes partExterno;

	@ManyToOne
	@JoinColumn(name="ID_POS_DOC")
	private PosDoc posDoc;

    @ManyToOne
    @JoinColumn(name="ID_EGRESSO")
    private Egresso egresso;
	
	/** Verifica se é responsável pela turma */
	@Column(name="IN_RESPONSAVEL")
	private boolean inResponsavel;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Identificador da pessoa selecionada */
	@Transient
	private long idPessoaSelecionada;
	
	/** Transient que representa a titulação */
	@Transient
	private TituloPessoaFisica tituloPessoaFisica;

	public DocenteTurma(){
		turma = new Turma();
		relacionamento = new RelacionamentoPessoa();
		relacionamento.setSubPapel(new PapelPessoa());
		relacionamento.setSuperPapel(new PapelPessoa());
		
		relacionamento.getSubPapel().setPessoa(new PessoaFisica());
		relacionamento.getSuperPapel().setPessoa(new PessoaJuridica());
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getCargaHoraria() {
		return cargaHoraria;
	}
	
	/**
	 * Retorna a {@link IPessoaCategoriaMembro} se acordo com o preenchimento da classe
	 * @return
	 */
	public IPessoaCategoriaMembro getIPessoaCategoriaMembro(){
		if(ValidatorUtil.isNotEmpty(discente)){
			return discente;
		}else if(ValidatorUtil.isNotEmpty(docente)){
			return docente;
		}else if(ValidatorUtil.isNotEmpty(partExterno)) {
			return partExterno;
		}else if(ValidatorUtil.isNotEmpty(posDoc)) {
			return posDoc;
		} else if(ValidatorUtil.isNotEmpty(egresso)) {
            return egresso;
        }
		else{
			return null;
		}
	}
	
	/**
	 * Usado no relatório de indicadores de disciplina
	 * 
	 * @return
	 */
	public int getCargaHorariaCalculada(double creditosDisciplina) {
		int retorno = 0;
		
		if(turma.getTurmaDisciplinaCurso().get(0).getCurso().getCargaHoraria(creditosDisciplina) == 0)
			return 100;
		
		retorno = (int) ((cargaHoraria * 100)/turma.getTurmaDisciplinaCurso().get(0).getCurso().getCargaHoraria(creditosDisciplina));
		
		return retorno;
	}
	
	/**
	 * Retorna a descrição da categoria
	 * @return
	 */
	public String getDescricaoCategoria(){
		String descricao = "";
		
		TipoPapelPessoa tipo = getCategoria();
		if(ValidatorUtil.isNotEmpty(tipo)){
			descricao = tipo.getDescricaoEstatica();
			
			if(ValidatorUtil.isNotEmpty(discente))
				descricao += " - "+discente.getGrauAcademico().getDenominacao();
			
			if(!ValidatorUtil.isEmpty(egresso) && !ValidatorUtil.isEmpty(egresso.getDiscente()) 
					&& !ValidatorUtil.isEmpty(egresso.getDiscente().getGrauAcademico())) {
				descricao += " - "+egresso.getDiscente().getGrauAcademico().getDenominacao();
			}
			
			if(!ValidatorUtil.isEmpty(docente) && !ValidatorUtil.isEmpty(docente.getCategorias())) {
				String categorias = "Docente - ";
				
				for(int i=0; i < docente.getCategorias().size(); i++) {
					if(i > 0 )
						categorias += ", ";
					
					categorias +=  docente.getCategorias().get(i).getCategoriaDocente().getDenominacao();
				}
				
				return categorias;
			}
		}
		
		return descricao;
	}
	
	public TipoPapelPessoa getCategoria() {
		return relacionamento.getSubPapel().getTipoPapel();
	}
	
	public Pessoa getPessoa() {
		return relacionamento.getSubPapel().getPessoa();
	}

	public void setCargaHoraria(long cargaHoraria) {
		this.cargaHoraria = cargaHoraria;
	}

	public Turma getTurma() {
		return turma;
	}

	public void setTurma(Turma turma) {
		this.turma = turma;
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

	public boolean isInResponsavel() {
		return inResponsavel;
	}

	public void setInResponsavel(boolean inResponsavel) {
		this.inResponsavel = inResponsavel;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof DocenteTurma){
			if(this.getId() != 0)
				return ((DocenteTurma)obj).getId() == this.getId();
		}
		return false;
	}

	public RelacionamentoPessoa getRelacionamento() {
		return relacionamento;
	}

	public void setRelacionamento(RelacionamentoPessoa relacionamento) {
		this.relacionamento = relacionamento;
	}

	public Discente getDiscente() {
		return discente;
	}

	public void setDiscente(Discente discente) {
		this.discente = discente;
	}

	public long getIdPessoaSelecionada() {
		return idPessoaSelecionada;
	}

	public void setIdPessoaSelecionada(long idPessoaSelecionada) {
		this.idPessoaSelecionada = idPessoaSelecionada;
	}

	public Docente getDocente() {
		return docente;
	}

	public void setDocente(Docente docente) {
		this.docente = docente;
	}

	public ParticipanteProgramaIes getPartExterno() {
		return partExterno;
	}

	public void setPartExterno(ParticipanteProgramaIes partExterno) {
		this.partExterno = partExterno;
	}
	
	public TituloPessoaFisica getTituloPessoaFisica() {
		return tituloPessoaFisica;
	}

	public void setTituloPessoaFisica(TituloPessoaFisica tituloPessoaFisica) {
		this.tituloPessoaFisica = tituloPessoaFisica;
	}

	public PosDoc getPosDoc() {
		return posDoc;
	}

	public void setPosDoc(PosDoc posDoc) {
		this.posDoc = posDoc;
	}

	public Egresso getEgresso() {    
		return egresso;  
	}

    public void setEgresso(Egresso egresso) {    
    	this.egresso = egresso;  
    }
}
