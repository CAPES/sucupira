package br.gov.capes.sucupira.qualis.dominio;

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
 * Indica os tipos das fases para as quais o evento deverá transitar. 
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="tipo_situacao_fase_evento_area", schema="ppg_qualis")
public class TipoSituacaoFaseEventoArea implements PersistDBLog{
	
	public static final long ABERTO = 1;
	
	public static final long AGUARDANDO_LIBERACAO_COORDENADOR = 3;
	
	public static final long EM_CLASSIFICACAO = 4;
	
	public static final long CHANCELADO = 5;
	
	public static final long PUBLICADO = 6;
	
	public static final long CONCLUIDO = 7;
	
	public static final long ARQUIVADO = 8;
	
	public static final long ESTORNADO = 9;
	
	public static final long AGUARDANDO_LIBERACAO_CONSULTOR = 10;
	
	public static final long LIBERANDO_ACESSO = 11;
	
	public static final long ERRO_LIBERACAO_COORDENADOR = 12;

	/** Identificador da entidade. */
	@Id
	@Column(name="id_tp_sit_fase_evento_area")
	private long id;
	
	/** Indica o nome da fase. */
	@Column(name="nm_tp_sit_fase_evento_area")
	private String nome;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	public TipoSituacaoFaseEventoArea(){
		
	}
	
	public TipoSituacaoFaseEventoArea(long id){
		this.id = id;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}
	
	public boolean isAberto(){
		return id == ABERTO;
	}
	
	public boolean isAguardandoLiberacao(){
		return id == AGUARDANDO_LIBERACAO_COORDENADOR || id == AGUARDANDO_LIBERACAO_CONSULTOR;
	}
	
	public boolean isAguardandoLiberacaoCoordenador(){
		return id == AGUARDANDO_LIBERACAO_COORDENADOR;
	}
	
	public boolean isAguardandoLiberacaoConsultor(){
		return id == AGUARDANDO_LIBERACAO_CONSULTOR;
	}
	
	public boolean isEmClassificacao(){
		return id == EM_CLASSIFICACAO;
	}
	
	public boolean isChancelado(){
		return id == CHANCELADO;
	}
	
	public boolean isPublicado(){
		return id == PUBLICADO;
	}
	
	public boolean isConcluido(){
		return id == CONCLUIDO;
	}
	
	public boolean isArquivado(){
		return id == ARQUIVADO;
	}
	
	public boolean isEstornado(){
		return id == ESTORNADO;
	}
	
	public boolean isLiberandoAcesso(){
		return id == LIBERANDO_ACESSO;
	}
	
	public boolean isErroLiberacaoCoordenador(){
		return id == ERRO_LIBERACAO_COORDENADOR;
	}
	
	public boolean isNaoPermiteAlterarAcesso(){
		return isLiberandoAcesso() || isChancelado() || isPublicado() || isConcluido() || isArquivado();
	}
	
	public static List<Long> getTiposLiberacaoAcessoCoordenador(){
		List<Long> tipos = new ArrayList<Long>();
		
		tipos.add(ABERTO);
		tipos.add(LIBERANDO_ACESSO);
		tipos.add(ERRO_LIBERACAO_COORDENADOR);
		tipos.add(AGUARDANDO_LIBERACAO_COORDENADOR);
		tipos.add(AGUARDANDO_LIBERACAO_CONSULTOR);
		tipos.add(EM_CLASSIFICACAO);
		tipos.add(ESTORNADO);
		
		return tipos;
	}
	
	public static List<Long> getTiposComClassificacao(){
		List<Long> tipos = new ArrayList<Long>();
		
		tipos.add(EM_CLASSIFICACAO);
		tipos.add(CHANCELADO);
		tipos.add(CONCLUIDO);
		tipos.add(PUBLICADO);
		tipos.add(ARQUIVADO);
		tipos.add(ESTORNADO);
		
		return tipos;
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
	
}