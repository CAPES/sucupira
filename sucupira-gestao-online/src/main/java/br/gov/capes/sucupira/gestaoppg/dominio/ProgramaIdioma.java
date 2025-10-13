package br.gov.capes.sucupira.gestaoppg.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.Idioma;

/**
 * 
 * Esta entidade é responsável por armazenar os dados de idiomas dos programas de pós graduação.
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name="PROGRAMA_IDIOMA",schema="ppg_gestao")
public class ProgramaIdioma implements PersistDBLog {
	
	

	/** Chave Primária */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.SQ_PROGRAMA_IDIOMA", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_PROGRAMA_IDIOMA")
	private long id;

	/** Id do programa */
	@ManyToOne
	@JoinColumn(name="ID_PROGRAMA")	
	private Programa programa;
	
	/** Id do idioma */
	@ManyToOne
	@JoinColumn(name="ID_IDIOMA")
	private Idioma idioma;
	
	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public Idioma getIdioma() {
		return idioma;
	}

	public void setIdioma(Idioma idioma) {
		this.idioma = idioma;
	}

	/** Nome em inglês do programa */
	@Column(name="NM_PROGRAMA_IDIOMA")
	private String nomeIngles;
	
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

	public long getIdPrograma() {
		return programa.getId();
	}

	public void setIdPrograma(long idPrograma) {
		if(programa == null)
			programa = new Programa();
		programa.setId(idPrograma);
	}

	public void setIdIdioma(long idIdioma) {
		if(idioma == null)
			idioma = new Idioma();
		idioma.setId(idIdioma);
	}

	public String getNomeIngles() {
		return nomeIngles;
	}

	public void setNomeIngles(String nomeIngles) {
		this.nomeIngles = nomeIngles;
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
