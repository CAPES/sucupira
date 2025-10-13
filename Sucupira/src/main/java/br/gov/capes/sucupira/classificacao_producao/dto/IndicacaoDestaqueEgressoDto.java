//package br.gov.capes.sucupira.classificacao_producao.dto;
//
//import br.gov.capes.arq.dominio.IDto;
//import br.gov.capes.arq.util.CalendarUtil;
//import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
//import br.gov.capes.corporativo.dominio.PessoaFisica;
//import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
//import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueEgresso;
//import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
//import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
//import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
//import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
//
//public class IndicacaoDestaqueEgressoDto implements IDto<IndicacaoDestaqueEgresso>{
//
//	
//	private long id;
//
//	private long idPrograma;
//	
//	private String nomePrograma;
//	
//	private long idEventoIndicacao;
//	
//	private long idAddDiscente;
//	
//	private String nomeDiscente;
//	
//	private long idPessoa;
//	
//	private String justificativa;
//	
//	private IndicacaoEgressoDocumentoDto<IndicacaoDestaqueEgresso> documento;
//	
//	
//	public IndicacaoDestaqueEgressoDto() {
//		
//	}
//
//
//	@Override
//	public IndicacaoDestaqueEgresso dtoToDominio() {
//		
//		IndicacaoDestaqueEgresso indicacao = new IndicacaoDestaqueEgresso();
//		indicacao.setId(id);
//		indicacao.setAddDiscente(new AddDiscente(idAddDiscente));
//		indicacao.getAddDiscente().setNome(nomeDiscente);
//		
//		indicacao.setEventoIndicacao(new EventoIndicacaoDestaque(idEventoIndicacao));
//		indicacao.setPrograma(new Programa(idPrograma));
//		indicacao.getPrograma().setNome(nomePrograma);
//		
//		indicacao.setJustificativa(justificativa);
//		
//		return indicacao;
//	}
//
//	@Override
//	public void dominioToDto(IndicacaoDestaqueEgresso entidade) {
//
//		this.id = entidade.getId();
//		this.idPrograma = entidade.getPrograma().getId();
//		this.nomePrograma = entidade.getPrograma().getNome();
//		this.idEventoIndicacao = entidade.getEventoIndicacao().getId();
//		this.idAddDiscente = entidade.getAddDiscente().getId();
//		this.nomeDiscente = entidade.getAddDiscente().getNome();
//		this.justificativa = entidade.getJustificativa();
//	}
//
//
//	public long getId() {
//		return id;
//	}
//
//	public void setId(long id) {
//		this.id = id;
//	}
//
//	public long getIdPrograma() {
//		return idPrograma;
//	}
//
//	public void setIdPrograma(long idPrograma) {
//		this.idPrograma = idPrograma;
//	}
//	public String getNomePrograma() {
//		return nomePrograma;
//	}
//
//	public void setNomePrograma(String nomePrograma) {
//		this.nomePrograma = nomePrograma;
//	}
//
//	public long getIdEventoIndicacao() {
//		return idEventoIndicacao;
//	}
//
//	public void setIdEventoIndicacao(long idEventoIndicacao) {
//		this.idEventoIndicacao = idEventoIndicacao;
//	}
//
//	public long getIdAddDiscente() {
//		return idAddDiscente;
//	}
//
//	public void setIdAddDiscente(long idAddDiscente) {
//		this.idAddDiscente = idAddDiscente;
//	}
//
//	public String getNomeDiscente() {
//		return nomeDiscente;
//	}
//
//	public void setNomeDiscente(String nomeDiscente) {
//		this.nomeDiscente = nomeDiscente;
//	}
//
//	public long getIdPessoa() {
//		return idPessoa;
//	}
//
//	public void setIdPessoa(long idPessoa) {
//		this.idPessoa = idPessoa;
//	}
//
//	public String getJustificativa() {
//		return justificativa;
//	}
//
//	public void setJustificativa(String justificativa) {
//		this.justificativa = justificativa;
//	}
//
//	public IndicacaoEgressoDocumentoDto<IndicacaoDestaqueEgresso> getDocumento() {
//		return documento;
//	}
//
//	public void setDocumento(IndicacaoEgressoDocumentoDto<IndicacaoDestaqueEgresso> documento) {
//		this.documento = documento;
//	}
//	
//	
//}
