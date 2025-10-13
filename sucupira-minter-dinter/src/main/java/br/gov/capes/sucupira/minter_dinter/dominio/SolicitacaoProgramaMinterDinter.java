package br.gov.capes.sucupira.minter_dinter.dominio;

import java.util.ArrayList;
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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;

@Entity
@Table(schema="PPG_MINTER_DINTER", name="SOL_PROGRAMA_MINTER_DINTER")
public class SolicitacaoProgramaMinterDinter implements PersistDBLog {
	
	private static final long serialVersionUID = 8173170888523368818L;

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_MINTER_DINTER.SQ_SOL_PROGRAMA_MINTER_DINTER", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_SOL_PROGRAMA_MINTER_DINTER")
	private long id;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN) 
	@JoinColumn(name="ID_SOLICITACAO")
	private SolicitacaoCoordenador solicitacao;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN) 
	@JoinColumn(name="ID_PESSOA_FISICA_PROMOTORA")
	private PessoaFisica coordenadorPromotora;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN) 
	@JoinColumn(name="ID_TIPO_MINTER_DINTER")
	private TipoMinterDinter tipo;
	
	@Column(name="DT_INICIO")
	@Temporal(TemporalType.DATE)
	private Date dataInicio;

    @Column(name="DT_FIM")
    @Temporal(TemporalType.DATE)
    private Date dataFim;

    @Column(name="NR_VAGAS")
    private Integer quantidadeVagas;

    /** Município */
    @org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="id_municipio")
    private Municipio municipio;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	@Column(name="DH_ULTIMA_ALTERACAO")
	@Temporal(TemporalType.TIMESTAMP)
	private Date dhUltimaAlteracao;
	
	@Transient
	private List<SolicitacaoMinterDinterInstituicao> instituicoes;
	
	@Transient
	private SolicitacaoDocumento documentoFirmado;

	@Transient
	private SolicitacaoDocumento documentoFormaCaptacao;
	
	

	public SolicitacaoProgramaMinterDinter() {
		this.solicitacao = new SolicitacaoCoordenador();
		this.coordenadorPromotora = new PessoaFisica();
		this.tipo = new TipoMinterDinter();
		this.instituicoes = new ArrayList<SolicitacaoMinterDinterInstituicao>();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public SolicitacaoCoordenador getSolicitacao() {
		return solicitacao;
	}

	public void setSolicitacao(SolicitacaoCoordenador solicitacao) {
		this.solicitacao = solicitacao;
	}

	public PessoaFisica getCoordenadorPromotora() {
		return coordenadorPromotora;
	}

	public void setCoordenadorPromotora(PessoaFisica coordenadorPromotora) {
		this.coordenadorPromotora = coordenadorPromotora;
	}

	public TipoMinterDinter getTipo() {
		return tipo;
	}

	public void setTipo(TipoMinterDinter tipo) {
		this.tipo = tipo;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		SolicitacaoProgramaMinterDinter other = (SolicitacaoProgramaMinterDinter) obj;
		if (id != other.id)
			return false;
		return true;
	}

	public List<SolicitacaoMinterDinterInstituicao> getInstituicoes() {
		return instituicoes;
	}

	public void setInstituicoes(List<SolicitacaoMinterDinterInstituicao> instituicoes) {
		this.instituicoes = instituicoes;
	}

    public Date getDataFim() {
        return dataFim;
    }

    public void setDataFim(Date dataFim) {
        this.dataFim = dataFim;
    }

    public Integer getQuantidadeVagas() {
        return quantidadeVagas;
    }

    public void setQuantidadeVagas(Integer quantidadeVagas) {
        this.quantidadeVagas = quantidadeVagas;
    }

    public Municipio getMunicipio() {
        return municipio;
    }

    public void setMunicipio(Municipio municipio) {
        this.municipio = municipio;
    }

	public SolicitacaoDocumento getDocumentoFirmado() {
		if (documentoFirmado == null) {
			documentoFirmado = new SolicitacaoDocumento();
		}
		return documentoFirmado;
	}

	public void setDocumentoFirmado(SolicitacaoDocumento documentoFirmado) {
		this.documentoFirmado = documentoFirmado;
	}

	public SolicitacaoDocumento getDocumentoFormaCaptacao() {
		if (documentoFormaCaptacao == null) {
			documentoFormaCaptacao = new SolicitacaoDocumento();
		}
		return documentoFormaCaptacao;
	}

	public void setDocumentoFormaCaptacao(SolicitacaoDocumento documentoFormaCaptacao) {
		this.documentoFormaCaptacao = documentoFormaCaptacao;
	}
}
