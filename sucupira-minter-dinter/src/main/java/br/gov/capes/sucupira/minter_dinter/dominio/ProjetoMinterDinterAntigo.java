package br.gov.capes.sucupira.minter_dinter.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;

/**
 * Entidade responsável pelas informações de um projeto Minter/Dinter antigo 
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name = "projeto_minter_dinter_antigo", schema = "ppg_minter_dinter")
public class ProjetoMinterDinterAntigo implements PersistDBLog, ICloneable<ProjetoMinterDinterAntigo>{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.sq_projeto_minter_dinter_ant", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name = "id_projeto_antigo")
	private long id;
	
	@ManyToOne
	@JoinColumn(name="id_ies_receptora")
	/** Instituição receptora */
	private InstituicaoEnsino iesReceptora;
	
	/** Programa promotor */
	@ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Situação do projeto */
	@ManyToOne
	@JoinColumn(name="id_prop_tp_situacao")
	private TipoSituacaoProjeto tipoSituacao;
	
	/** Projeto Minter/Dinter que cadastrou o registro dessa entidade */
	@ManyToOne
	@JoinColumn(name="id_proposta_minter_dinter")
	private PropostaMinterDinter projeto;
	
	/** Nível do projeto Minter/Dinter */
	@ManyToOne
	@JoinColumn(name="id_tipo_minter_dinter")
	private TipoMinterDinter tipo;
	
	/** Indica se o projeto Minter/Dinter foi aprovado ou não */
	@Column(name="projeto_aprovado")
	private boolean projetoAprovado;
	
	/** Data de submissão do projeto */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_submissao")
	private Date dhSubmissao;
	
	/** Quantidade de vagas ofertadas */
	@Column(name="qt_vaga_ofertada")
	private long qtVagasOfertadas;
	
	/** Data de início do curso ofertado */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_inicio_curso")
	private Date dhInicioCurso;
	
	/** Data de término do curso ofertado */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_fim_curso")
	private Date dhFimCurso;
	
	/** Data de realização da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	@Lob
	@Column(name="tx_descricao_execucao ", columnDefinition="CLOB")
	private String descricaoExecucao;

	public ProjetoMinterDinterAntigo clone(){
		ProjetoMinterDinterAntigo projeto = CloneUtil.clone(this);
		projeto.iesReceptora = CloneUtil.clone(this.iesReceptora);
		projeto.programa = CloneUtil.clone(this.programa);
		projeto.projeto = CloneUtil.clone(this.projeto);
		projeto.tipo = CloneUtil.clone(this.tipo);
		
		return projeto;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public InstituicaoEnsino getIesReceptora() {
		return iesReceptora;
	}

	public void setIesReceptora(InstituicaoEnsino iesReceptora) {
		this.iesReceptora = iesReceptora;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public TipoSituacaoProjeto getTipoSituacao() {
		return tipoSituacao;
	}

	public void setTipoSituacao(TipoSituacaoProjeto tipoSituacao) {
		this.tipoSituacao = tipoSituacao;
	}

	public PropostaMinterDinter getProjeto() {
		return projeto;
	}

	public void setProjeto(PropostaMinterDinter projeto) {
		this.projeto = projeto;
	}

	public TipoMinterDinter getTipo() {
		return tipo;
	}

	public void setTipo(TipoMinterDinter tipo) {
		this.tipo = tipo;
	}

	public boolean isProjetoAprovado() {
		return projetoAprovado;
	}

	public void setProjetoAprovado(boolean projetoAprovado) {
		this.projetoAprovado = projetoAprovado;
	}

	public Date getDhSubmissao() {
		return dhSubmissao;
	}

	public void setDhSubmissao(Date dhSubmissao) {
		this.dhSubmissao = dhSubmissao;
	}

	public long getQtVagasOfertadas() {
		return qtVagasOfertadas;
	}

	public void setQtVagasOfertadas(long qtVagasOfertadas) {
		this.qtVagasOfertadas = qtVagasOfertadas;
	}

	public Date getDhInicioCurso() {
		return dhInicioCurso;
	}

	public void setDhInicioCurso(Date dhInicioCurso) {
		this.dhInicioCurso = dhInicioCurso;
	}

	public Date getDhFimCurso() {
		return dhFimCurso;
	}

	public void setDhFimCurso(Date dhFimCurso) {
		this.dhFimCurso = dhFimCurso;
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
		
		if(obj instanceof ProjetoMinterDinterAntigo){
			if(this.getId() != 0)
				return ((ProjetoMinterDinterAntigo)obj).getId() == this.getId();
		}
		return false;
	}

	public String getDescricaoExecucao() {
		return descricaoExecucao;
	}

	public void setDescricaoExecucao(String descricaoExecucao) {
		this.descricaoExecucao = descricaoExecucao;
	}
}
