package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;

/**
 * Entidade que representa um Membro de Projeto de Pesquisa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="membro_projeto", schema="ppg_online")
public class MembroProjeto extends PessoaCategoriaPrograma implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_membro_projeto", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_membro_projeto")
	private long id;
	
	/** Representa um projeto de pesquisa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_projeto_pesquisa")
	private ProjetoPesquisa projeto;
	
	/** Indica o membro responsável pelo projeto */
	@Column(name="tp_responsabilidade_membro")
	private boolean responsavelProjeto;
	
	/** Representa o relacionamento pessoa associado a um membro do projeto */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_relacionamento")
	private RelacionamentoPessoa relacionamento;
	
	/** Indica a data de início do projeto */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_inicio")
	private Date dataInicio;
	
	/** Indica a data de fim do projeto */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_fim")
	private Date dataFim;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Constutor padrão 
	 */
	public MembroProjeto(){
		projeto = new ProjetoPesquisa();
		relacionamento = new RelacionamentoPessoa();
		relacionamento.setSubPapel(new PapelPessoa());
		setPessoa(new PessoaFisica());
		setCategoria(new TipoPapelPessoa());
	}
	
	@Override
	public TipoPapelPessoa getCategoria() {
		return relacionamento.getSubPapel().getTipoPapel();
	}
	
	@Override
	public void setCategoria(TipoPapelPessoa tipo){
		getRelacionamento().getSubPapel().setTipoPapel(tipo);
	}
	
	public String getNomeCategoria(){
		if (ValidatorUtil.isNotEmpty(getRelacionamento())){
			if (ValidatorUtil.isNotEmpty(getRelacionamento().getSubPapel())){
				if (ValidatorUtil.isNotEmpty(getRelacionamento().getSubPapel().getPessoa())){
					String nome = getRelacionamento().getSubPapel().getPessoa().getNmPessoa();
					
					if (ValidatorUtil.isNotEmpty(getRelacionamento().getSubPapel().getTipoPapel()))
						nome += " ("+getRelacionamento().getSubPapel().getTipoPapel().getDescricao()+")";
					
					return nome;
				}
			}
		}
		
		return "";
	}
	
	/*
	 * Retorna o Id do discente associado ao membro de projeto
	 */
	public long getIdDiscente() {
		long idDiscente = 0;
		
		if(ValidatorUtil.isNotEmpty(discente))
			idDiscente = discente.getId();

		return idDiscente;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ProjetoPesquisa getProjeto() {
		return projeto;
	}

	public void setProjeto(ProjetoPesquisa projeto) {
		this.projeto = projeto;
	}

	public RelacionamentoPessoa getRelacionamento() {
		return relacionamento;
	}
	
	@Override
	public void setRelacionamento(RelacionamentoPessoa relacionamento) {
		this.relacionamento = relacionamento;
	}
	
	public Pessoa getPessoa() {
		return relacionamento.getSubPapel().getPessoa();
	}
	
	public void setPessoa(Pessoa pessoa) {
		this.relacionamento.getSubPapel().setPessoa(pessoa);
	}
	
	public boolean isResponsavelProjeto() {
		return responsavelProjeto;
	}

	public void setResponsavelProjeto(boolean responsavelProjeto) {
		this.responsavelProjeto = responsavelProjeto;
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
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof MembroProjeto){
			if(this.getId() != 0)
				return ((MembroProjeto)obj).getId() == this.getId();
		}
		return false;
	}
	
	public String getDescricaoCategoriaPortalPublico(){
		String descricao = "";
		
		TipoPapelPessoa tipo = getCategoria();
		if(ValidatorUtil.isNotEmpty(tipo)){
			descricao = tipo.getDescricaoEstatica();
			
			if(ValidatorUtil.isNotEmpty(discente))
				descricao += " - "+discente.getGrauAcademico().getDenominacao();
			
			if(!ValidatorUtil.isEmpty(egresso) && !ValidatorUtil.isEmpty(egresso.getDiscente())) {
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

}
