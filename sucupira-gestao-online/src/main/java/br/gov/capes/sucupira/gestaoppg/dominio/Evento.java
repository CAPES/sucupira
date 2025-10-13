package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa o Evento
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="evento",schema="ppg_gestao")
public class Evento implements PersistDBLog {
	
	/**
	 * Constantes que indicam o evento para a coleta de informações
	 * e para a proposta de novos cursos.
	 */
	public final static long COLETA_INFORMACAO = 1;
	public final static long PROPOSTA_CURSOS_NOVOS_ACADEMICO = 2;
	public final static long PROPOSTA_CURSOS_NOVOS_PROFISSIONAL = 20;
	
	/**
	 * Constantes que indicam o evento para o calendário de solicitações.
	 */
	public final static long CADASTRO_VEICULO = 3;
	public final static long CADASTRO_FINANCIADORES = 4;
	public final static long CADASTRO_PROGRAMA_FOMENTO_EXTERNO = 5;
	public final static long DESATIVACAO_CURSO_PROGRAMA = 6;
	public final static long MUDANCA_AREA_BASICA = 7;
	public final static long MUDANCA_NOME_PROGRAMA = 8;
	public final static long MUDANCA_NOME_CURSO = 9;
	public final static long MUDANCA_DATA_INICIO_CURSO = 10;
	public final static long REGISTRO_FUNCIONAMENTO_CURSO = 11;
	
	public final static long ANALISE_MERITO_PCN = 12;
	
	public final static long APLICACAO_EXAME_TOEFL = 13;
	
	public final static long QUALIS = 15;
	
	public final static long INICIO_MINTER_DINTER = 16;
	
	public final static long FIM_MINTER_DINTER = 17;
	
	public final static long ANALISE_MERITO_MINTER_DINTER = 18;
	
	/** Eventos para submissão de projeto minter/dinter */
	public final static long PROPOSTA_MINTER_DINTER_ACADEMICO = 14;
	public final static long PROPOSTA_MINTER_DINTER_PROFISSIONAL = 19;
	
	public final static long ANALISE_MERITO_PROGRAMA = 21;
	
	public final static long GLOSA = 22;
	
	public final static long MUDANCA_MODALIDADE = 23;
	
    public final static long MUDANCA_NOME = 24;
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_evento")
	private long id;

	/** Denominação de um evento */
	@Column(name="nm_evento")
	private String denominacao;
	
	/** Data de realização de um evento */
	@Temporal(TemporalType.DATE)
	@Column(name = "DT_INICIO")
	private Date dataInicio;
	
	/** Data de fim de um evento */
	@Temporal(TemporalType.DATE)
	@Column(name = "DT_FIM")
	private Date dataFim;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	public Evento() {
		
	}
	
	public Evento(long id) {
		this.id = id;
	}
	
	public boolean isColetaInformacao(){
		return this.id == COLETA_INFORMACAO;
	}
	
	public boolean isAnaliseMeritoAPCN(){
		return this.id == ANALISE_MERITO_PCN;
	}
	
	public boolean isAnaliseMeritoMinterDinter(){
		return this.id == ANALISE_MERITO_MINTER_DINTER;
	}
	
	public boolean isAnaliseMeritoPrograma(){
		return this.id == ANALISE_MERITO_PROGRAMA;
	}
	
	public boolean isPropostaCursosNovosAcademico(){
		return this.id == PROPOSTA_CURSOS_NOVOS_ACADEMICO;
	}
	
	public boolean isPropostaCursosNovosProfissional(){
		return this.id == PROPOSTA_CURSOS_NOVOS_PROFISSIONAL;
	}
	
	public boolean isPropostaMinterDinterAcademico(){
		return this.id == PROPOSTA_MINTER_DINTER_ACADEMICO;
	}
	
	public boolean isPropostaMinterDinterProfissional(){
		return this.id == PROPOSTA_MINTER_DINTER_PROFISSIONAL;
	}
	
	public boolean isQualis(){
		return this.id == QUALIS;
	}
	
	public boolean isEventoCursosNovos(){
		return isPropostaCursosNovosAcademico() || isPropostaCursosNovosProfissional();
	}
	
	public boolean isAnaliseMerito(){
		return isAnaliseMeritoAPCN() || isAnaliseMeritoMinterDinter() || isAnaliseMeritoPrograma();
	}
	
	public boolean isGlosa(){
		return this.id == GLOSA;
	}
	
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
	
	/**
	 * Retorna a lista eventos disponíveis para cadastro de formulários
	 * @return
	 */
	public static List<Evento> getEventosFormulario(){
		List<Evento> eventos = new ArrayList<Evento>();
		eventos.add(new Evento(Evento.COLETA_INFORMACAO));
		eventos.add(new Evento(Evento.PROPOSTA_CURSOS_NOVOS_ACADEMICO));
		eventos.add(new Evento(Evento.ANALISE_MERITO_PCN));
		eventos.add(new Evento(Evento.ANALISE_MERITO_MINTER_DINTER));
		eventos.add(new Evento(Evento.ANALISE_MERITO_PROGRAMA));
		return eventos;
	}
	
	/**
	 * Retorna os eventos base do sistema
	 * @return
	 */
	public static List<Evento> getEventosBase(){
		List<Evento> eventos = new ArrayList<Evento>();
		eventos.add(new Evento(Evento.QUALIS));
		return eventos;
	}
	
	/**
	 * Retorna os eventos base do sistema
	 * @return
	 */
	public static List<Evento> getEventosColetaAndPropostaCursoNovo(){
		List<Evento> eventos = new ArrayList<Evento>();
		eventos.add(new Evento(Evento.PROPOSTA_CURSOS_NOVOS_ACADEMICO));
		eventos.add(new Evento(Evento.PROPOSTA_CURSOS_NOVOS_PROFISSIONAL));
		eventos.add(new Evento(Evento.COLETA_INFORMACAO));
		return eventos;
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
		Evento other = (Evento) obj;
		if (id != other.id)
			return false;
		return true;
	}
	
}
