package br.gov.capes.sucupira.minter_dinter.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * 
 * Entidade responsável pelo cargo/função do coordenador da IES promotora e receptora de um programa minter dinter
 * @author Rafael Amorim
 *
 */

@Entity
@Table(schema="ppg_minter_dinter", name="tipo_cargo_coordenador")
public class TipoCargoCoordenador implements PersistDBLog{
	
	/** Constante que indica que o coordenador é um docente permanente no programa de pós-graduação da ies promotora */
	public static final int DOCENTE_PERMANENTE_PROGRAMA_IES_PROMOTORA = 1;
	
	/** Constante que indica que o coordenador é um docente visitante no programa de pós-graduação da ies promotora */
	public static final int DOCENTE_VISITANTE_PROGRAMA_IES_PROMOTORA = 2;
	
	/** Constante que indica que o coordenador é um docente colaborador no programa de pós-graduação da ies promotora */
	public static final int DOCENTE_COLABORADOR_PROGRAMA_IES_PROMOTORA = 3;
	
	/** Constante que indica que o coordenador é um pesquisador ou pós-doc no programa promotor */
	public static final int PESQUISADOR_POSDOC_PROGRAMA_PROMOTOR = 4;
	
	/** Constante que indica que o coordenador é um docente na ies receptora */
	public static final int DOCENTE_IES_RECEPTORA = 5;
	
	/** Constante que indica que o coordenador é um pesquisador ou pós-doc no programa promotor */
	public static final int PESQUISADOR_POSDOC_IES_RECEPTORA = 6;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName = "ppg_minter_dinter.sq_tipo_cargo_coordenador", allocationSize = 1)
	@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="seqGenerator")
	@Column(name="id_tipo_cargo_coordenador")
	private long id;
	
	/** Descrição do cargo ou função do coordenador */
	@Column(name="ds_cargo_coordenador_md")
	private String descricao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name = "ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	public TipoCargoCoordenador(){
		
	}
	
	public TipoCargoCoordenador(long id){
		this.id = id;
	}

	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public String getDenominacao(){
		
		if (this.id == DOCENTE_PERMANENTE_PROGRAMA_IES_PROMOTORA)
			return "Docente Permanente no Programa de Pós-Graduação da Instituição Promotora";
		if (this.id == DOCENTE_VISITANTE_PROGRAMA_IES_PROMOTORA)
			return "Docente Visitante no Programa de Pós-Graduação da Instituição Promotora";
		if (this.id == DOCENTE_COLABORADOR_PROGRAMA_IES_PROMOTORA)
			return "Docente Colaborador no Programa de Pós-Graduação da Instituição Promotora";
		if (this.id == PESQUISADOR_POSDOC_PROGRAMA_PROMOTOR)
			return "Pesquisador ou Pós-Doc no Programa Promotor";
		if (this.id == DOCENTE_IES_RECEPTORA)
			return "Docente da Instituição Receptora";
		if (this.id == PESQUISADOR_POSDOC_IES_RECEPTORA)
			return "Pesquisador ou Pós-Doc na Instituição Receptora";
		
		return null;
		
	}
	
	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	@Override
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	@Override
	public void setDhUltimaAlteracao(Date dataUltimaAlteracao) {
		this.dhUltimaAlteracao = dataUltimaAlteracao;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String usuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = usuarioUltimaAlteracao;
	}

}
