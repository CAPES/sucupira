package br.gov.capes.sucupira.classificacao_producao.dto;

import br.gov.capes.arq.dominio.IDto;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueDocente;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

public class IndicacaoDestaqueDocenteDto implements IDto<IndicacaoDestaqueDocente>{

	
	private long id;

	private long idPrograma;
	
	private String nomePrograma;
	
	private long idInstituicaoEnsino;
	
	private String nomeInstituicaoEnsino;
	
	private long idEventoIndicacao;
	
	private long idAddProducao;
	
	private String tituloProducao;
	
	private long idAddDocente;
	
	private String nomeDocente;
	
	private long idPessoa;
	
	private long idTipoProducao;
	
	private String nomeTipoProducao;
	
	private long idSubtipoProducao;
	
	private String nomeSubtipoProducao;
	
	private int anoPublicacao;

	private String justificativa;
	
	private String nomeAutorPrincipal;
	
	private long idAutorPrincipal;
	
	private boolean isIesPrincipal;
	
	private long idProgramaOrigemMigracao;
	
	private IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueDocente> documento;
	
	public IndicacaoDestaqueDocenteDto() {
		
	}

	@Override
	public IndicacaoDestaqueDocente dtoToDominio() {
		
		IndicacaoDestaqueDocente indicacao = new IndicacaoDestaqueDocente();
		indicacao.setId(id);
		indicacao.setAddDocente(new AddDocente(idAddDocente));
		indicacao.getAddDocente().setNome(nomeDocente);
		
		indicacao.setAddProducao(new AddProducao(idAddProducao));
		indicacao.getAddProducao().setNome(tituloProducao);
		
		indicacao.getAddProducao().setIdTipoProducao(idTipoProducao);
		indicacao.getAddProducao().setTipoProducao(nomeTipoProducao);
		
		indicacao.setPessoaFisica(new PessoaFisica(idPessoa));
		indicacao.getPessoaFisica().setNmPessoa(nomeDocente);
		
		indicacao.setEventoIndicacao(new EventoIndicacaoDestaque(idEventoIndicacao));
		indicacao.setInstituicaoEnsino(new InstituicaoEnsino(idInstituicaoEnsino));
		indicacao.setPrograma(new Programa(idPrograma));
		indicacao.setJustificativa(justificativa);
		
		return indicacao;
	}

	@Override
	public void dominioToDto(IndicacaoDestaqueDocente entidade) {

		this.id = entidade.getId();
		this.idPrograma = entidade.getPrograma().getId();
		this.nomePrograma = entidade.getPrograma().getNome();
		this.idInstituicaoEnsino= entidade.getInstituicaoEnsino().getId();
		this.nomeInstituicaoEnsino = entidade.getInstituicaoEnsino().getNmPessoa();
		this.idEventoIndicacao = entidade.getEventoIndicacao().getId();
		this.idAddProducao = entidade.getAddProducao().getId();
		this.tituloProducao = entidade.getAddProducao().getNome();
		this.idAddDocente = entidade.getAddDocente().getId();
		this.idPessoa = entidade.getPessoaFisica().getId();
		this.nomeDocente = entidade.getAddDocente().getNome();
		this.idTipoProducao = entidade.getAddProducao().getIdTipoProducao();
		this.nomeTipoProducao = entidade.getAddProducao().getTipoProducao();
		this.idSubtipoProducao = entidade.getAddProducao().getIdSubtipoProducao();
		this.nomeSubtipoProducao = entidade.getAddProducao().getSubtipoProducao();
		this.anoPublicacao = CalendarUtil.getAno(entidade.getAddProducao().getDataDefesa()!=null?entidade.getAddProducao().getDataDefesa():entidade.getAddProducao().getDataProducao());
		this.justificativa = entidade.getJustificativa();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdAddProducao() {
		return idAddProducao;
	}

	public void setIdAddProducao(long idAddProducao) {
		this.idAddProducao = idAddProducao;
	}

	public String getTituloProducao() {
		return tituloProducao;
	}

	public void setTituloProducao(String tituloProducao) {
		this.tituloProducao = tituloProducao;
	}

	public long getIdAddDocente() {
		return idAddDocente;
	}

	public void setIdAddDocente(long idAddDocente) {
		this.idAddDocente = idAddDocente;
	}

	public String getNomeDocente() {
		return nomeDocente;
	}

	public void setNomeDocente(String nomeDocente) {
		this.nomeDocente = nomeDocente;
	}

	public long getIdTipoProducao() {
		return idTipoProducao;
	}

	public void setIdTipoProducao(long idTipoProducao) {
		this.idTipoProducao = idTipoProducao;
	}

	public String getNomeTipoProducao() {
		return nomeTipoProducao;
	}

	public void setNomeTipoProducao(String nomeTipoProducao) {
		this.nomeTipoProducao = nomeTipoProducao;
	}

	public int getAnoPublicacao() {
		return anoPublicacao;
	}

	public void setAnoPublicacao(int anoPublicacao) {
		this.anoPublicacao = anoPublicacao;
	}


	public long getIdEventoIndicacao() {
		return idEventoIndicacao;
	}


	public void setIdEventoIndicacao(long idEventoIndicacao) {
		this.idEventoIndicacao = idEventoIndicacao;
	}


	public long getIdPrograma() {
		return idPrograma;
	}


	public void setIdPrograma(long idPrograma) {
		this.idPrograma = idPrograma;
	}


	public String getNomePrograma() {
		return nomePrograma;
	}


	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}


	public long getIdInstituicaoEnsino() {
		return idInstituicaoEnsino;
	}


	public void setIdInstituicaoEnsino(long idInstituicaoEnsino) {
		this.idInstituicaoEnsino = idInstituicaoEnsino;
	}


	public String getNomeInstituicaoEnsino() {
		return nomeInstituicaoEnsino;
	}


	public void setNomeInstituicaoEnsino(String nomeInstituicaoEnsino) {
		this.nomeInstituicaoEnsino = nomeInstituicaoEnsino;
	}


	public String getJustificativa() {
		return justificativa;
	}


	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}


	public IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueDocente> getDocumento() {
		return documento;
	}


	public void setDocumento(IndicacaoDestaqueDocumentoDto<IndicacaoDestaqueDocente> documento) {
		this.documento = documento;
	}


	public long getIdPessoa() {
		return idPessoa;
	}


	public void setIdPessoa(long idPessoa) {
		this.idPessoa = idPessoa;
	}


	public long getIdSubtipoProducao() {
		return idSubtipoProducao;
	}


	public void setIdSubtipoProducao(long idSubtipoProducao) {
		this.idSubtipoProducao = idSubtipoProducao;
	}


	public String getNomeSubtipoProducao() {
		return nomeSubtipoProducao;
	}


	public void setNomeSubtipoProducao(String nomeSubtipoProducao) {
		this.nomeSubtipoProducao = nomeSubtipoProducao;
	}

	public String getNomeAutorPrincipal() {
		return nomeAutorPrincipal;
	}

	public void setNomeAutorPrincipal(String nomeAutorPrincipal) {
		this.nomeAutorPrincipal = nomeAutorPrincipal;
	}

	public long getIdAutorPrincipal() {
		return idAutorPrincipal;
	}

	public void setIdAutorPrincipal(long idAutorPrincipal) {
		this.idAutorPrincipal = idAutorPrincipal;
	}

	public boolean isIesPrincipal() {
		return isIesPrincipal;
	}

	public void setIesPrincipal(boolean isIesPrincipal) {
		this.isIesPrincipal = isIesPrincipal;
	}

	public long getIdProgramaOrigemMigracao() {
		return idProgramaOrigemMigracao;
	}

	public void setIdProgramaOrigemMigracao(long idProgramaOrigemMigracao) {
		this.idProgramaOrigemMigracao = idProgramaOrigemMigracao;
	}
	
}
