package br.gov.capes.sucupira.coletaonline.dominio;

import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.MappedSuperclass;
import javax.persistence.Transient;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Classe agrupadora das colunas comuns para pessoas no programa
 * 
 * @author Jusabe Samuel
 *
 */
@MappedSuperclass
public abstract class PessoaCategoriaPrograma {

	/** Representa o programa de pós-graduação associado a pessoa/entidade extendida */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	protected Programa programa;
	
	/** Indica o Discente relacionado associado a pessoa/entidade extendida */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_discente")
	protected Discente discente;
	
	/** Representa o participante externo associado a pessoa/entidade extendida */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_PARTICIPANTE_PPG_IES")
	protected ParticipanteProgramaIes partExterno;
	
	/** Representa o Docente a ser associado a pessoa/entidade extendida */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_docente")
	protected Docente docente;

	/** Representa o Pós-Doc a ser associado a pessoa/entidade extendida */
	@ManyToOne
	@JoinColumn(name="ID_POS_DOC")
	private PosDoc posDoc;

    /** Representa o Egresso a ser associado a pessoa/entidade extendida */
    @ManyToOne
    @JoinColumn(name="ID_EGRESSO")
	protected Egresso egresso;
	
	/** Identificador de discente ou docente ou participante externo selecionado */
	@Transient
	protected long idPessoaCategoriaProgramaSelecionada;
	
	/** Méthodo abstrado para retorno da categoria da pessoa */
	public abstract TipoPapelPessoa getCategoria();
	
	/** Méthodo abstrado para setar a categoria da pessoa */
	public abstract void setCategoria(TipoPapelPessoa tipo);
	
	/** Méthodo abstrado para settar o relacionamento */
	public abstract void setRelacionamento(RelacionamentoPessoa rel);
	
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
			
			if(ValidatorUtil.isNotEmpty(egresso) && ValidatorUtil.isNotEmpty(egresso.getDiscente().getGrauAcademico().getDenominacao()))
				descricao += " - "+egresso.getDiscente().getGrauAcademico().getDenominacao();
		}
		
		return descricao;
	}
	
	/**
	 * Retorna o id da entidade discente, docente ou participante externo
	 * @return
	 */
	public long getIdEntidade(){
		IPessoaCategoriaMembro p = getIPessoaCategoriaMembro();
		return p != null ? p.getId() : 0;
	}
	
	/**
	 * Retorna o IPessoaCategoriaMembro com base no discente, docente ou participante externo
	 * @return
	 */
	public IPessoaCategoriaMembro getIPessoaCategoriaMembro(){
		if(ValidatorUtil.isNotEmpty(discente)){
			return discente;
		}else if(ValidatorUtil.isNotEmpty(docente)){
			return docente;
		}else if(ValidatorUtil.isNotEmpty(partExterno)){
			return partExterno;
		} else if (ValidatorUtil.isNotEmpty(posDoc))
			return posDoc;
        else if (ValidatorUtil.isNotEmpty(egresso))
            return egresso;
		return null;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public Discente getDiscente() {
		return discente;
	}

	public void setDiscente(Discente discente) {
		this.discente = discente;
	}

	public ParticipanteProgramaIes getPartExterno() {
		return partExterno;
	}

	public void setPartExterno(ParticipanteProgramaIes partExterno) {
		this.partExterno = partExterno;
	}

	public Docente getDocente() {
		return docente;
	}

	public void setDocente(Docente docente) {
		this.docente = docente;
	}

	public long getIdPessoaCategoriaProgramaSelecionada() {
		return idPessoaCategoriaProgramaSelecionada;
	}

	public void setIdPessoaCategoriaProgramaSelecionada(
			long idPessoaCategoriaProgramaSelecionada) {
		this.idPessoaCategoriaProgramaSelecionada = idPessoaCategoriaProgramaSelecionada;
	}

	public PosDoc getPosDoc() {
		return posDoc;
	}

	public void setPosDoc(PosDoc posDoc) {
		this.posDoc = posDoc;
	}

    public Egresso getEgresso() {   return egresso;  }

    public void setEgresso(Egresso egresso) {     this.egresso = egresso; }
}
