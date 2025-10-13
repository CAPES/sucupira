package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa o motivo do afastamento
 * 
 * @author Jusabe Samuel
 */
@Entity
@Table(name="motivo_afastamento", schema="ppg_online")
public class MotivoAfastamento implements PersistDBLog {

	public static final long ESTAGIO_POS_DOUTORAL = 1; 
	public static final long ESTAGIO_SENIOR = 2; 
	public static final long OUTRO_MOTIVO = 3; 
	public static final long OUTRA_ATIVIDADE_EDUCAÇÃO  = 4;
	public static final long VISITA_COLABORACAO  = 5; 
	public static final long VISITA_TECNICA  = 6; 
	public static final long OUTRO_TIPO_AFASTAMENTO_SERVICO_PPG = 7;
	public static final long LICENCA_MATERNIDADE_PATERNIDADE = 8;
	
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_motivo_afastamento")
	private long id;

	/** Denominação do afastamento */
	@Column(name="nm_motivo_afastamento")
	private String denominacao;
	
	/** Descrição do afastamento */
	@Column(name="ds_motivo_afastamento")
	private String descricao;
	
	/** Data de início do afastamento */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_INICIO")
	private Date dataInicio;
	
	/** Data de fim do afastamento */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_FIM")
	private Date dataFim;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getDenominacao() {
		return denominacao;
	}

	public void setDenominacao(String denominacao) {
		this.denominacao = denominacao;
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

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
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
	
	public boolean isEstagioPosDoutoral(){
		return id == ESTAGIO_POS_DOUTORAL;
	}
	
	public boolean isEstagioSenio(){
		return id == ESTAGIO_SENIOR;
	}
	
	public boolean isVisitaColaboracao(){
		return id == VISITA_COLABORACAO;
	}
	
	public boolean isVisitaTecnica(){
		return id == VISITA_TECNICA;
	}
	
	public boolean isOutrosTiposAfastamentoServicoPpg(){
		return id == OUTRO_TIPO_AFASTAMENTO_SERVICO_PPG;
	}
	
	public boolean isEstagioPosDoutoralOuSenior(){
		return isEstagioPosDoutoral() || isEstagioSenio() || isVisitaColaboracao() ||  isVisitaTecnica() || isOutrosTiposAfastamentoServicoPpg();
	}
	
	public static String getDsById(long id) {
		if(id == ESTAGIO_POS_DOUTORAL)
			return "ESTÁGIO PÓS-DOUTORAL";
		else if(id == ESTAGIO_SENIOR)
			return "ESTÁGIO SÊNIOR";
		else if(id == LICENCA_MATERNIDADE_PATERNIDADE)
			return "LICENÇA MATERNIDADE/PATERNIDADE/ ADOTANTE";
		else if(id == OUTRA_ATIVIDADE_EDUCAÇÃO)
			return "OUTRO TIPO DE AFASTAMENTO";
		else if(id == OUTRO_MOTIVO)
			return "OUTRO MOTIVO";
		else if(id == OUTRO_TIPO_AFASTAMENTO_SERVICO_PPG)
			return "OUTRO TIPO DE AFASTAMENTO A SERVIÇO DO PPG";
		else if(id == VISITA_COLABORACAO)
			return "VISITAS PARA COLABORAÇÃO";
		else if(id == VISITA_TECNICA)
			return "VISITAS TÉCNICAS";
		
		return "";
	}

}
