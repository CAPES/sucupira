package br.gov.capes.sucupira.coletaonline.dominio;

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

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;

/**
 * Entidade que representa uma banca examinadora de TCC
 * 
 * @author Thiago Adelino
 *
 */
@Entity
@Table(name="banca_examinadora", schema="ppg_online")
public class BancaExaminadora extends PessoaCategoriaPrograma implements PersistDBLog, ICloneable<BancaExaminadora>{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_ONLINE.SQ_BANCA_EXAMINADORA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_banca_examinadora")
	private long id;

	/** Associa o trabalho de conclusão do autor a ser examinada */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_trabalho_conclusao")
	private TrabalhoConclusao trabalhoConclusao;
	
	/** Representa o relacionamento pessoa */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_rel_membro", referencedColumnName="id_relacionamento")
	private RelacionamentoPessoa relacionamentoPessoa;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	public BancaExaminadora(){
		
	}
	
	public void init(){
		setTrabalhoConclusao(new TrabalhoConclusao());
		setRelacionamentoPessoa(new RelacionamentoPessoa());
		getRelacionamentoPessoa().setSubPapel(new PapelPessoa());
		getRelacionamentoPessoa().getSubPapel().setTipoPapel(new TipoPapelPessoa());
		getRelacionamentoPessoa().getSubPapel().setPessoa(new PessoaFisica());
	}
	
	public BancaExaminadora clone(){
		BancaExaminadora clone = new BancaExaminadora();
		clone.init();
		clone.id = this.id;
		clone.trabalhoConclusao = ValidatorUtil.isNotEmpty(this.trabalhoConclusao) ? CloneUtil.clone(this.trabalhoConclusao) : null;
		clone.relacionamentoPessoa = ValidatorUtil.isNotEmpty(this.relacionamentoPessoa) ? CloneUtil.clone(this.relacionamentoPessoa) : null;
		clone.programa = ValidatorUtil.isNotEmpty(this.programa) ? CloneUtil.clone(this.programa) : null;
		clone.discente = ValidatorUtil.isNotEmpty(this.discente) ? CloneUtil.clone(this.discente) : null;
		clone.docente = ValidatorUtil.isNotEmpty(this.docente) ? CloneUtil.clone(this.docente) : null;
		clone.partExterno = ValidatorUtil.isNotEmpty(this.partExterno) ? CloneUtil.clone(this.partExterno) : null;
		return clone;
	}
	
	@Override
	public TipoPapelPessoa getCategoria() {
		return relacionamentoPessoa.getSubPapel().getTipoPapel();
	}
	
	@Override
	public void setCategoria(TipoPapelPessoa tipo){
		getRelacionamentoPessoa().getSubPapel().setTipoPapel(tipo);
	}
	
	@Override
	public void setRelacionamento(RelacionamentoPessoa rel){
		setRelacionamentoPessoa(rel);
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public RelacionamentoPessoa getRelacionamentoPessoa() {
		return relacionamentoPessoa;
	}

	public void setRelacionamentoPessoa(RelacionamentoPessoa relacionamentoPessoa) {
		this.relacionamentoPessoa = relacionamentoPessoa;
	}
	
	public Pessoa getPessoa() {
		return relacionamentoPessoa.getSubPapel().getPessoa();
	}
	
	public TrabalhoConclusao getTrabalhoConclusao() {
		return trabalhoConclusao;
	}

	public void setTrabalhoConclusao(TrabalhoConclusao trabalhoConclusao) {
		this.trabalhoConclusao = trabalhoConclusao;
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
		
		if(obj instanceof BancaExaminadora){
			if(this.getId() != 0)
				return ((BancaExaminadora)obj).getId() == this.getId();
		}
		return false;
	}
	
	/**
	 * Retorna o tipo de orientador
	 * 
	 * @return
	 */
	public String getTipoMembro(){
		if(relacionamentoPessoa == null || relacionamentoPessoa.getTipoRelacionamento() == null)
			return "";
		
		if(relacionamentoPessoa.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_DOCENCIA)
			return "Docente";
		else if(relacionamentoPessoa.getTipoRelacionamento().getId() == TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO)
			return "Participante Externo";
	
		return "";
	}
	
	/**
	 * Retorna o tipo de orientador
	 * 
	 * @return
	 */
	public String getNomeTipoMembro(){
		if(relacionamentoPessoa == null || ValidatorUtil.isEmpty(relacionamentoPessoa.getPessoa().getId()))
			return "";
		
		String tipo = getTipoMembro();
		
		if(ValidatorUtil.isNotEmpty(relacionamentoPessoa.getPessoa().getId()))
			return relacionamentoPessoa.getPessoa().getNmPessoa() + ((tipo.isEmpty()) ? "" : " ("+tipo+")");
		
		return "";

	}
	
	public String getDescricaoCategoriaPortalPublico(){
		String descricao = "";
		
		TipoPapelPessoa tipo = getCategoria();
		if(ValidatorUtil.isNotEmpty(tipo)){
			descricao = tipo.getDescricaoEstatica();
			
			if(ValidatorUtil.isNotEmpty(discente))
				descricao += " - "+discente.getGrauAcademico().getDenominacao();
			
			if(!ValidatorUtil.isEmpty(egresso) && !ValidatorUtil.isEmpty(egresso.getDiscente()))
				descricao += " - "+ egresso.getDiscente().getGrauAcademico().getDenominacao();
			
			if(!ValidatorUtil.isEmpty(docente) && !ValidatorUtil.isEmpty(docente.getCategorias())) {
				String categorias = "Docente - ";
				
				if(docente.getCategorias() != null) {
					
					for(DocenteRelacionamentoCategoria o: docente.getCategorias()) {
						if(o.getCategoriaDocente().getDenominacao() == null)
							return null;
					}	
					
					for(int i=0; i < docente.getCategorias().size(); i++) {
						if(i > 0 )
							categorias += ", ";
						
						categorias +=  docente.getCategorias().get(i).getCategoriaDocente().getDenominacao();
					}
				}
				
				return categorias;
			}
		}
		
		return descricao;
	}
}
