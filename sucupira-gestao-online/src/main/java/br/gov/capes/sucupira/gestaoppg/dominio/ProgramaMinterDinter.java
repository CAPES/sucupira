package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.OrderBy;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.arquivos.dominio.EntidadeComArquivo;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaMinterDinterAdapter;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;

/**
 * Representa um Programa Interinstitucional: Minter ou Dinter
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="minter_dinter", schema="ppg_gestao")
public class ProgramaMinterDinter implements PersistDBLog, EntidadeComArquivo<MinterDinterDocumento>, ProgramaMinterDinterAdapter {
	
	/** Indica a chave primária */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_minter_dinter", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_minter_dinter")
	private long id;
	
	/** Indica o Programa/Instituição Mantenedora */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa_instituicao_ensino")
	private ProgramaInstituicaoEnsino programaIes;

	/** Indica a ies receptora do programa */
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_INSTITUICAO_ENSINO")	
	private InstituicaoEnsino instituicaoEnsino;	
	
	/** Indica o tipo do programa */
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_TIPO_MINTER_DINTER")	
	private TipoMinterDinter tipoPrograma;
	
	/** Indica o código da proposta */
	@Column(name="cd_proposta")
	private String codigoProposta;
	
	/** Indica o início da vigência */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_inicio")
	private Date inicio;
	
	/** Indica o fim da vigência */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_fim")
	private Date fim;

    @Lob
    @Column(name="TX_OBSERVACOES",columnDefinition = "clob")
    private String observacao;
    
    @Lob
    @Column(name="TX_OBSERVACOES_DAV",columnDefinition = "clob")
    private String observacaoDav;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@OneToMany(mappedBy = "programaMinterDinter", fetch=FetchType.LAZY)
	private List<MinterDinterInstituicao> instituicoes;
	
	@OneToMany(mappedBy = "minterDinter", fetch=FetchType.LAZY)
	private List<MinterDinterDocumento> documentos;
	
	@OneToMany(mappedBy = "minterDinter", fetch=FetchType.LAZY)
    @OrderBy("inicio desc ")
	private List<MinterDinterCoordenadorPromotor> coordenadoresPromotor;
	
	@OneToOne(mappedBy = "minterDinter", fetch = FetchType.LAZY)
	private MinterDinterDetalhamento detalhamento;

    /** Indica se o programa está selecionado */
    @Transient
    private boolean selecionado;

    @Transient
    private Date novaDataInicio;

    @Transient
    private Date novaDataFim;
	
	@Transient
	private MinterDinterCoordenadorPromotor coordenadorAtual;

	@Transient
    private SolicitacaoCoordenador solicitacaoCoordenador;
	
	@Transient
	private String ufIesPromotora;
	
	@Transient
	private String ufIesReceptora;

	@Transient
	private Date dhRecomendacaoProposta;
	
	
	/** Documentos anexados ao minter dinter */
	
	public ProgramaMinterDinter(){
		programaIes = new ProgramaInstituicaoEnsino();
		programaIes.setInstituicaoEnsino(new InstituicaoEnsino());
		programaIes.setPrograma(new Programa());
		tipoPrograma = new TipoMinterDinter();
		instituicoes = new ArrayList<MinterDinterInstituicao>();
		documentos = new ArrayList<MinterDinterDocumento>();
		coordenadoresPromotor = new ArrayList<MinterDinterCoordenadorPromotor>();
		detalhamento = new MinterDinterDetalhamento();
	}

	public ProgramaMinterDinter(long id){
		this.id= id;
	}
	
	/**
	 * Retorna a descrição de um programa Minter/Dinter
	 * 
	 * @return
	 */
	public String getDescricao(){
		if (instituicoes.isEmpty())
			return "(" + tipoPrograma.getDescricao() + ") " + codigoProposta;
		else
			return "(" + tipoPrograma.getDescricao() + ") " + codigoProposta + " - " + getDescricaoIesReceptora();
	}

	public String getDescricaoInstituicoesReceptoras() {
		String retorno = "";

		if (ValidatorUtil.isNotEmpty(instituicoes)) {
			for (int i = 0; i < instituicoes.size(); i++) {
				retorno += instituicoes.get(i).getInstituicao().getNmPessoa() + (i == (instituicoes.size() - 1) ? "" : ", ");
			}
		}

		return retorno;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ProgramaInstituicaoEnsino getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ProgramaInstituicaoEnsino programaIes) {
		this.programaIes = programaIes;
	}
		
	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}
	
	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}
		
	public Programa getPrograma() {
		return programaIes.getPrograma();
	}

	public void setPrograma(Programa programa) {
		this.programaIes.setPrograma(programa);
	}
	
	public InstituicaoEnsino getIesMantenedora() {
		return programaIes.getInstituicaoEnsino();
	}

	public void setIesMantenedora(InstituicaoEnsino iesMantenedora) {
		this.programaIes.setInstituicaoEnsino(iesMantenedora);
	}

	public TipoMinterDinter getTipoPrograma() {
		return tipoPrograma;
	}

	public void setTipoPrograma(TipoMinterDinter tipoPrograma) {
		this.tipoPrograma = tipoPrograma;
	}

	public String getCodigoProposta() {
		return codigoProposta;
	}

	public void setCodigoProposta(String codigoProposta) {
		this.codigoProposta = codigoProposta;
	}

	public Date getInicio() {
		return inicio;
	}

	public void setInicio(Date inicio) {
		this.inicio = inicio;
	}

	public Date getFim() {
		return fim;
	}

	public void setFim(Date fim) {
		this.fim = fim;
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
	
	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}
	
	public Date getNovaDataInicio() {
		return novaDataInicio;
	}

	public void setNovaDataInicio(Date novaDataInicio) {
		this.novaDataInicio = novaDataInicio;
	}
	
	public Date getNovaDataFim() {
		return novaDataFim;
	}

	public void setNovaDataFim(Date novaDataFim) {
		this.novaDataFim = novaDataFim;
	}

	public String getObservacaoDav() {
		return observacaoDav;
	}
	
	public void setObservacaoDav(String observacaoDav) {
		this.observacaoDav = observacaoDav;
	}

	public Date getDhRecomendacaoProposta() {return dhRecomendacaoProposta;}

	public void setDhRecomendacaoProposta(Date dhRecomendacaoProposta) {this.dhRecomendacaoProposta = dhRecomendacaoProposta;}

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
		
		if(obj instanceof ProgramaMinterDinter){
			if(this.getId() != 0)
				return ((ProgramaMinterDinter)obj).getId() == this.getId();
		}
		return false;
	}

	public List<MinterDinterInstituicao> getInstituicoes() {
		return instituicoes;
	}

	public void setInstituicoes(List<MinterDinterInstituicao> instituicoes) {
		this.instituicoes = instituicoes;
	}

    public SolicitacaoCoordenador getSolicitacaoCoordenador() {
        return solicitacaoCoordenador;
    }

    public void setSolicitacaoCoordenador(SolicitacaoCoordenador solicitacaoCoordenador) {
        this.solicitacaoCoordenador = solicitacaoCoordenador;
    }
	
	public List<MinterDinterDocumento> getDocumentos() {
		return documentos;
	}

	public void setDocumentos(List<MinterDinterDocumento> documentos) {
		this.documentos = documentos;
	}

	public List<MinterDinterCoordenadorPromotor> getCoordenadoresPromotor() {
		return coordenadoresPromotor;
	}

	public void setCoordenadoresPromotor(List<MinterDinterCoordenadorPromotor> coordenadoresPromotor) {
		this.coordenadoresPromotor = coordenadoresPromotor;
	}

	public MinterDinterDetalhamento getDetalhamento() {
		return detalhamento;
	}

	public void setDetalhamento(MinterDinterDetalhamento detalhamento) {
		this.detalhamento = detalhamento;
	}

	public MinterDinterCoordenadorPromotor getCoordenadorAtual() {
		return coordenadorAtual;
	}

	public void setCoordenadorAtual(MinterDinterCoordenadorPromotor coordenadorAtual) {
		this.coordenadorAtual = coordenadorAtual;
	}

	public String getDescricaoIesReceptora() {
		String saida = new String();
		if (ValidatorUtil.isNotEmpty(instituicoes)) {
			for (int i=0 ; i < instituicoes.size() ; i++) {
				saida += instituicoes.get(i).getInstituicao().getDescricao();
				if (i < instituicoes.size()-1)
					saida += ", ";
			}
		}
		return saida;
	}


    /**
     * Só permitir alterar caso o minter esteja vigente ou
     * que a diferença do ano da data fim seja no máximo um ano em relação ao ano atual
     * @return
     */
	public boolean isPossivelEditar() {
	    if(ValidatorUtil.isNotEmpty(inicio)) {
	        if( CalendarUtil.descartarHoras(new Date()).after(inicio) || CalendarUtil.descartarHoras(new Date()).equals(inicio) ) {
	            if(ValidatorUtil.isEmpty(fim)) {
	                return true;
                } else {
	                int anoFimMinter = CalendarUtil.getAno(fim);
	                int diferecaAnos = Math.abs(anoFimMinter - CalendarUtil.getAnoAtual());
	                if( diferecaAnos <= 1) {
	                    return true;
                    }
                }
            }
        }
	    return false;
    }

	@Override
	public String getDescritorArquivo() {
		return null;
	}

	@Override
	public List<MinterDinterDocumento> getArquivos() {
		return documentos;
	}

	@Override
	public List<MinterDinterDocumento> getArquivosRemovidos() {
		return null;
	}

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public String getUfIesPromotora() {
		return ufIesPromotora;
	}

	public void setUfIesPromotora(String ufIesPromotora) {
		this.ufIesPromotora = ufIesPromotora;
	}

	public String getUfIesReceptora() {
		return ufIesReceptora;
	}

	public void setUfIesReceptora(String ufIesReceptora) {
		this.ufIesReceptora = ufIesReceptora;
	}
	
    
    
}
