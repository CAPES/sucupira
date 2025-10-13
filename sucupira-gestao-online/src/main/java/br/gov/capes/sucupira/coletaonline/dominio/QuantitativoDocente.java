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
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa o quantitativo do docente
 * 
 * @author Thiago Adelino
 *
 */
@Entity
@Table(name="docente_quantitativo", schema="ppg_online")
public class QuantitativoDocente implements PersistDBLog {

	/** Armazena o código identificador do quantitativo de docentes */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_docente_quantitativo", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_docente_quantitativo")
	private long id;
	
	/** Indica o ano do quantitativo do docente. */
	@Column(name="an_docente_quantitativo")
	private int ano;
	
	/** Armazena o identificador do docente */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_docente")
	private Docente docente;

	/** Representa o número de horas por aula ministradas em cursos de graduação */
	@Column(name="qt_carga_horaria_anual_grad")
	private int qtCargaHorariaAnualGrad;

	/** Representa o número de alunos de mestrado coorientados pelo docente */
	@Column(name="QT_COORIENTACAO_DOUTORADO", updatable=false)
	private int qtCoorientacaoDoutorado;

	/** Representa o número de alunos de mestrado coorientados pelo docente */
	@Column(name="qt_coorientacao_mestrado", updatable=false)
	private int qtCoorientacaoMestrado;

	/** Representa o número de alunos de mestrado coorientados pelo docente */
	@Column(name="QT_COORIENTACAO_MESTRADO_PROF", updatable=false)
	private int qtCoorientacaoMestradoProf;

	/** Representa a quantidade de disciplinas ministradas pelo docente */
	@Column(name="nr_disciplina")
	private int nrDisciplina;

	/** Armazena a quantidade de discentes orientados em seus projetos finais  
	 * de graduação */
	@Column(name="qt_orientando_projeto_final")
	private int qtOrientandoProjetoFinal;

	/** Armazena a quantidade de discentes orientados em iniciação científica */
	@Column(name="qt_orientando_iniciacao_cienti")
	private int qtOrientandoIniciacaoCientifica;

	/** Armazena a quantidade de discentes orientados em tutoria */
	@Column(name="qt_orientando_tutoria")
	private int qtOrientandoTutoria;

	/** Armazena a quantidade de discentes orientados em monitoria */
	@Column(name="qt_orientando_outro")
	private int qtOrientandoOutro;

	/** Representa o número de alunos de mestrado orientados pelo docente */
	@Column(name="qt_orientando_mestrado", updatable=false)
	private int qtOrientandoMestrado;
	
	/** Representa o número de alunos de doutorado orientados pelo docente */
	@Column(name="qt_orientando_doutorado", updatable=false)
	private int qtOrientandoDoutorado;

	/** Representa o número de alunos de mestrado profissional orientados pelo docente */
	@Column(name="qt_orientado_mestrado_prof", updatable=false)
	private int qtOrientandoMestradoProf;
	
	/** Representa o número de alunos de doutorado profissionais orientados pelo docente */
	@Column(name="qt_orientando_doutorado_prof", updatable=false)
	private int qtOrientandoDoutoradoProf;

	/** Representa o número de alunos orientandos de início a docência */
	@Column(name="QT_ORIENTANDO_INIC_DOCENCIA")
	private int qtOrientacaoInicioDocencia;

	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Transiente para o relatorio de indicadores de atuação acadêmica */
	@Transient
	private int qtBanca;
	
	/** Transient que representa o quantitativo de membros do projeto */
	@Transient
	private int qtMembroProjeto;
	
	/** Transient que representa a quantidade de membros no projeto inicial */
	@Transient
	private int qtMembroProjetoPrincipal;
	
	/** Transient que representa o número de Disciplinas */
	@Transient
	private int nrDisciplinasPos;
	
	/** Transient que representa a soma das cargas horárias em uma disciplina */
	@Transient
	private int somaCargaHorariaDisciplina;

	/** Transient que representa de doutorados profissionais coorientados pelo docente*/
	@Transient
	private int qtCoorientacaoDoutoradoProf;
	
	@Override
	public long getId() {
		return this.id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public int getQtOrientandoProjetoFinal() {
		return qtOrientandoProjetoFinal;
	}

	public void setQtOrientandoProjetoFinal(int qtOrientandoProjetoFinal) {
		this.qtOrientandoProjetoFinal = qtOrientandoProjetoFinal;
	}

	public int getQtOrientandoIniciacaoCientifica() {
		return qtOrientandoIniciacaoCientifica;
	}

	public void setQtOrientandoIniciacaoCientifica(
			int qtOrientandoIniciacaoCientifica) {
		this.qtOrientandoIniciacaoCientifica = qtOrientandoIniciacaoCientifica;
	}

	public int getQtOrientandoTutoria() {
		return qtOrientandoTutoria;
	}

	public void setQtOrientandoTutoria(int qtOrientandoTutoria) {
		this.qtOrientandoTutoria = qtOrientandoTutoria;
	}

	public int getQtOrientandoOutro() {
		return qtOrientandoOutro;
	}

	public void setQtOrientandoOutro(int qtOrientandoOutro) {
		this.qtOrientandoOutro = qtOrientandoOutro;
	}

	public int getNrDisciplina() {
		return nrDisciplina;
	}

	public void setNrDisciplina(int nrDisciplina) {
		this.nrDisciplina = nrDisciplina;
	}

	public int getQtCargaHorariaAnualGrad() {
		return qtCargaHorariaAnualGrad;
	}

	public void setQtCargaHorariaAnualGrad(int qtCargaHorariaAnualGrad) {
		this.qtCargaHorariaAnualGrad = qtCargaHorariaAnualGrad;
	}

	public int getQtOrientandoMestrado() {
		return qtOrientandoMestrado;
	}

	public void setQtOrientandoMestrado(int qtOrientandoMestrado) {
		this.qtOrientandoMestrado = qtOrientandoMestrado;
	}

	public int getQtOrientandoDoutorado() {
		return qtOrientandoDoutorado;
	}

	public void setQtOrientandoDoutorado(int qtOrientandoDoutorado) {
		this.qtOrientandoDoutorado = qtOrientandoDoutorado;
	}

	public int getQtOrientandoMestradoProf() {
		return qtOrientandoMestradoProf;
	}

	public void setQtOrientandoMestradoProf(int qtOrientandoMestradoProf) {
		this.qtOrientandoMestradoProf = qtOrientandoMestradoProf;
	}

	public int getQtCoorientacaoMestrado() {
		return qtCoorientacaoMestrado;
	}

	public void setQtCoorientacaoMestrado(int qtCoorientacaoMestrado) {
		this.qtCoorientacaoMestrado = qtCoorientacaoMestrado;
	}

	public int getQtCoorientacaoDoutoradoProf() {
		return qtCoorientacaoDoutoradoProf;
	}

	public void setQtCoorientacaoDoutoradoProf(int qtCoorientacaoDoutoradoProf) {
		this.qtCoorientacaoDoutoradoProf = qtCoorientacaoDoutoradoProf;
	}
	
	public int getQtOrientandoDoutoradoProf() {
		return qtOrientandoDoutoradoProf;
	}

	public void setQtOrientandoDoutoradoProf(int qtOrientandoDoutoradoProf) {
		this.qtOrientandoDoutoradoProf = qtOrientandoDoutoradoProf;
	}

	public int getQtCoorientacaoDoutorado() {
		return qtCoorientacaoDoutorado;
	}

	public void setQtCoorientacaoDoutorado(int qtCoorientacaoDoutorado) {
		this.qtCoorientacaoDoutorado = qtCoorientacaoDoutorado;
	}

	public int getQtCoorientacaoMestradoProf() {
		return qtCoorientacaoMestradoProf;
	}

	public void setQtCoorientacaoMestradoProf(int qtCoorientacaoMestradoProf) {
		this.qtCoorientacaoMestradoProf = qtCoorientacaoMestradoProf;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public Docente getDocente() {
		return docente;
	}

	public void setDocente(Docente docente) {
		this.docente = docente;
	}

	public int getQtOrientacaoInicioDocencia() {
		return qtOrientacaoInicioDocencia;
	}

	public void setQtOrientacaoInicioDocencia(int qtOrientacaoInicioDocencia) {
		this.qtOrientacaoInicioDocencia = qtOrientacaoInicioDocencia;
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

	public int getQtBanca() {
		return qtBanca;
	}

	public void setQtBanca(int qtBanca) {
		this.qtBanca = qtBanca;
	}

	public int getQtMembroProjeto() {
		return qtMembroProjeto;
	}

	public void setQtMembroProjeto(int qtMembroProjeto) {
		this.qtMembroProjeto = qtMembroProjeto;
	}

	public int getSomaCargaHorariaDisciplina() {
		return somaCargaHorariaDisciplina;
	}

	public void setSomaCargaHorariaDisciplina(int somaCargaHorariaDisciplina) {
		this.somaCargaHorariaDisciplina = somaCargaHorariaDisciplina;
	}

	public int getNrDisciplinasPos() {
		return nrDisciplinasPos;
	}

	public void setNrDisciplinasPos(int nrDisciplinasPos) {
		this.nrDisciplinasPos = nrDisciplinasPos;
	}

	public int getQtMembroProjetoPrincipal() {
		return qtMembroProjetoPrincipal;
	}

	public void setQtMembroProjetoPrincipal(int qtMembroProjetoPrincipal) {
		this.qtMembroProjetoPrincipal = qtMembroProjetoPrincipal;
	}
	
	public void copy(QuantitativoDocente q){
		id = q.getId();
		ano = q.getAno();
		docente = q.getDocente();
		qtCargaHorariaAnualGrad = q.getQtCargaHorariaAnualGrad();
		qtCoorientacaoDoutorado = q.getQtCoorientacaoDoutorado();
		qtCoorientacaoMestrado = q.getQtCoorientacaoMestrado();
		qtCoorientacaoMestradoProf = q.getQtCoorientacaoMestradoProf();
		nrDisciplina = q.getNrDisciplina();
		qtOrientandoProjetoFinal = q.getQtOrientandoProjetoFinal();
		qtOrientandoIniciacaoCientifica = q.getQtOrientandoIniciacaoCientifica();
		qtOrientandoTutoria = q.getQtOrientandoTutoria();
		qtOrientandoOutro = q.getQtOrientandoOutro();
		qtOrientandoMestrado = q.getQtOrientandoMestrado();
		qtOrientandoDoutorado = q.getQtOrientandoDoutorado();
		qtOrientandoMestradoProf = q.getQtOrientandoMestradoProf();
		qtOrientacaoInicioDocencia = q.getQtOrientacaoInicioDocencia();
		dhUltimaAlteracao = q.getDhUltimaAlteracao();
		dsUsuarioUltimaAlteracao = q.getDsUsuarioUltimaAlteracao();
	}

	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof QuantitativoDocente){
			if(this.getId() != 0)
				return ((QuantitativoDocente)obj).getId() == this.getId();
		}
		return false;
	}
	
}