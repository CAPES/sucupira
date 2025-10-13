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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.coletaonline.jsf.QuantitativoHelper;

/**
 * Entidade que representa o quantitativo do docente da ies receptora do projeto minter/dinter
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name="quant_docente_minter_dinter", schema="ppg_minter_dinter")
public class QuantitativoDocenteMinterDinter implements PersistDBLog {
	
	public static final int ULTIMOS_ANOS = 3;
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_MINTER_DINTER.SQ_QUANT_DOCENTE_MINTER_DINTER", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_quant_docente_minter_dinter")
	private long id;
	
	/** Docente que possui o quantitativo */
	@ManyToOne
	@JoinColumn(name="id_docente_minter_dinter")
	private DocenteMinterDinter docente;
	
	/** Ano base do quantitativo */
	@Column(name="an_base")
	private int anoBase;

	/** Quantidade de mestrado acadêmico */
	@Column(name="qt_mestrado_academico")
	private int qtMestradoAcademico;
	
	/** Quantidade de mestrado profissional */
	@Column(name="qt_mestrado_profissional")
	private int qtMestradoProfissional;
	
	/** Quantidade de doutorado */
	@Column(name="qt_doutorado")
	private int qtDoutorado;
	
	/** Quantidade de tutoria */
	@Column(name="qt_tutoria")
	private int qtTutoria;
	
	/** Quantidade de monografia de graduacao*/
	@Column(name="qt_monografia_graduacao")
	private int qtMonografiaGraduacao;
	
	/** Quantidade de iniciação científica */
	@Column(name="qt_iniciacao_cientifica")
	private int qtIniciacaoCientifica;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public static List<QuantitativoDocenteMinterDinter> construirQuantitativos(){
		
		List<QuantitativoDocenteMinterDinter> quantitativos = new ArrayList<QuantitativoDocenteMinterDinter>();
		
		int menorAnoLimite = QuantitativoHelper.MENOR_ANO_LIMITE;
		int ultimosAnos = QuantitativoDocenteMinterDinter.ULTIMOS_ANOS;
		while(ultimosAnos > 0){
			if (CalendarUtil.getAnoAtual() - ultimosAnos < menorAnoLimite)
				break;
			
			int ano = CalendarUtil.getAnoAtual() - ultimosAnos;
			QuantitativoDocenteMinterDinter qnt = new QuantitativoDocenteMinterDinter();
			qnt.setAnoBase(ano);
			quantitativos.add(qnt);
			
			ultimosAnos--;
			
		}
		
		return quantitativos;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public DocenteMinterDinter getDocente() {
		return docente;
	}

	public void setDocente(DocenteMinterDinter docente) {
		this.docente = docente;
	}

	public int getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(int anoBase) {
		this.anoBase = anoBase;
	}
	
	public int getQtMestradoAcademico() {
		return qtMestradoAcademico;
	}

	public void setQtMestradoAcademico(int qtMestradoAcademico) {
		this.qtMestradoAcademico = qtMestradoAcademico;
	}

	public int getQtMestradoProfissional() {
		return qtMestradoProfissional;
	}

	public void setQtMestradoProfissional(int qtMestradoProfissional) {
		this.qtMestradoProfissional = qtMestradoProfissional;
	}

	public int getQtDoutorado() {
		return qtDoutorado;
	}

	public void setQtDoutorado(int qtDoutorado) {
		this.qtDoutorado = qtDoutorado;
	}

	public int getQtTutoria() {
		return qtTutoria;
	}

	public void setQtTutoria(int qtTutoria) {
		this.qtTutoria = qtTutoria;
	}

	public int getQtMonografiaGraduacao() {
		return qtMonografiaGraduacao;
	}

	public void setQtMonografiaGraduacao(int qtMonografiaGraduacao) {
		this.qtMonografiaGraduacao = qtMonografiaGraduacao;
	}

	public int getQtIniciacaoCientifica() {
		return qtIniciacaoCientifica;
	}

	public void setQtIniciacaoCientifica(int qtIniciacaoCientifica) {
		this.qtIniciacaoCientifica = qtIniciacaoCientifica;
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
	
}
