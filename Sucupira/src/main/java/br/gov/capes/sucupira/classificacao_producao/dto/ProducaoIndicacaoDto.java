package br.gov.capes.sucupira.classificacao_producao.dto;

import java.util.List;

import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueDocente;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

public class ProducaoIndicacaoDto {
	
	private Long idAddProducao;
	private Boolean trabalhoConclusao;
	
	private Long idTipoProducao;
	private String nmTipoProducao;
	
	private Long idSubtipoProducao;
	private String nmSubtipoProducao;
	
	private String titulo;
	private Integer ano;
	private String justificativa;
	private Long idDocumento;

	private Long idEventoIndicacao;
	private Long idPrograma;
	private Long idIes;
	
	
	private Long idAutorPrincipal;
	private String nomeAutorPrincipal;
	
	private IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueDocente> documento;
	
	public boolean isTrabalhoConclusao() {
		if(idTipoProducao==null)
			return false;
		return idTipoProducao.equals(TipoProducao.TRABALHO_CONCLUSAO);
	}
	
	private List<DocenteProducaoDto> docentes;
	
	
	public Long getIdAddProducao() {
		return idAddProducao;
	}

	public void setIdAddProducao(Long idAddProducao) {
		this.idAddProducao = idAddProducao;
	}

	public Boolean getTrabalhoConclusao() {
		return trabalhoConclusao;
	}

	public void setTrabalhoConclusao(Boolean trabalhoConclusao) {
		this.trabalhoConclusao = trabalhoConclusao;
	}

	public Long getIdTipoProducao() {
		return idTipoProducao;
	}

	public void setIdTipoProducao(Long idTipoProducao) {
		this.idTipoProducao = idTipoProducao;
	}

	public String getNmTipoProducao() {
		return nmTipoProducao;
	}

	public void setNmTipoProducao(String nmTipoProducao) {
		this.nmTipoProducao = nmTipoProducao;
	}

	public Long getIdSubtipoProducao() {
		return idSubtipoProducao;
	}

	public void setIdSubtipoProducao(Long idSubtipoProducao) {
		this.idSubtipoProducao = idSubtipoProducao;
	}

	public String getNmSubtipoProducao() {
		return nmSubtipoProducao;
	}

	public void setNmSubtipoProducao(String nmSubtipoProducao) {
		this.nmSubtipoProducao = nmSubtipoProducao;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public Long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(Long idDocumento) {
		this.idDocumento = idDocumento;
	}

	public List<DocenteProducaoDto> getDocentes() {
		return docentes;
	}

	public void setDocentes(List<DocenteProducaoDto> docentes) {
		this.docentes = docentes;
	}

	public Long getIdEventoIndicacao() {
		return idEventoIndicacao;
	}

	public void setIdEventoIndicacao(Long idEventoIndicacao) {
		this.idEventoIndicacao = idEventoIndicacao;
	}

	public Long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(Long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public Long getIdIes() {
		return idIes;
	}

	public void setIdIes(Long idIes) {
		this.idIes = idIes;
	}

	public String getNomeAutorPrincipal() {
		return nomeAutorPrincipal;
	}

	public void setNomeAutorPrincipal(String nomeAutorPrincipal) {
		this.nomeAutorPrincipal = nomeAutorPrincipal;
	}

	public Long getIdAutorPrincipal() {
		return idAutorPrincipal;
	}

	public void setIdAutorPrincipal(Long idAutorPrincipal) {
		this.idAutorPrincipal = idAutorPrincipal;
	}

	public IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueDocente> getDocumento() {
		return documento;
	}

	public void setDocumento(IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueDocente> documento) {
		this.documento = documento;
	}
	
	
	
	
}
