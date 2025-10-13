package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueEgressoDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueEgresso;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoEgressoDocumento;
import br.gov.capes.sucupira.classificacao_producao.dto.EgressoIndicacaoDto;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDiscenteDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddDocenteDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddParticipanteExternoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddPosDocDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBancaProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCategoriaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplinaTurmaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMembroProjeto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTipoParticipacao;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;

/**
 * 
 * @author Rafael Amorim
 * Visualização do egresso utilizado na funcionalidade de indicação de egressos de destaque
 * Nesta funcionalidade são utilizados dados de AddDiscente para representar o egresso
 *
 */
@SucupiraScoped
public class VisualizacaoEgressoIndicacaoMBean extends SucupiraMBean<AddDiscente> {
	
	private EgressoIndicacaoDto egresso;
	
	private List<Pair<String, String>> participacoes;
	
	private Programa programa;
	
	private static final String TRANSACAO = "sucupira_indicacaoEgressoDestaque_gerenciar";
	private static final String TRANSACAO_PREENCHER_FICHA = "sucupira_preencherFichaAvaliacaoDestaque_gerenciar";
	
	private IndicacaoDestaqueEgresso indicacao;
	
	@Inject
	private ArquivoMBean arquivoMBean;
	
	private Arquivo arquivo;
	
	@Inject
	private PortalColetaOnlineMBean portalColetaMBean;
	
	@PostConstruct
	public void init() {
		
		SegurancaUtil.checkTransaction(getUsuarioLogado(), TRANSACAO, TRANSACAO_PREENCHER_FICHA);
		
		long idAddDiscente = getParameterLong("idAddDiscente");
		
		egresso = new EgressoIndicacaoDto();
		
		if (isExisteParametro("idIndicacao")) {
			indicacao = getGenericDao().findByPrimaryKey(IndicacaoDestaqueEgresso.class, getParameterLong("idIndicacao"));
			idAddDiscente = indicacao.getAddDiscente().getId();
			IndicacaoEgressoDocumento documento = getDao(IndicacaoDestaqueEgressoDao.class).findByExactField(IndicacaoEgressoDocumento.class, "indicacaoDestaqueEgresso.id", indicacao.getId());
			
			if (ValidatorUtil.isNotEmpty(documento)) {
				arquivo = new Arquivo(documento.getIdDocumento());
				arquivo.setNome(documento.getNomeDocumento());
				documento.setArquivo(arquivo);
				indicacao.setDocumento(documento);
			}
			
			programa = indicacao.getPrograma();
		} else {
			indicacao = null;
			programa = getGenericDao().findByPrimaryKey(Programa.class, portalColetaMBean.getProgramaIes().getPrograma().getId());
		}			
				
		List<AddDiscente> lista = getDao(AddDiscenteDao.class).findByIds(Arrays.asList(idAddDiscente), false);
		if (ValidatorUtil.isNotEmpty(lista))
			egresso.setAddDiscente(lista.get(0));
		
		egresso.setTurmas(getGenericDao().findByField(AddDisciplinaTurmaDocente.class, "addDiscente.id", idAddDiscente));
		
		egresso.setMembroProjetos(getGenericDao().findByField(AddMembroProjeto.class, "addDiscente.id", idAddDiscente));
		
		egresso.setProducoes(getDao(AddProducaoDao.class).findProducoesByAddDiscente(idAddDiscente));
		
		egresso.setBancas(getGenericDao().findByField(AddBancaProducao.class, "addDiscente.id", idAddDiscente));
		
		if (egresso.getAddDiscente().getIdPessoa() > 0) {
			List<TituloPessoaFisica> titulos = getDao(TituloPessoaFisicaDao.class).findTitulosByPessoaProgramaGrau(egresso.getAddDiscente().getIdPessoa(), programa.getId(), egresso.getAddDiscente().getIdGrauAcademico());
			if (ValidatorUtil.isNotEmpty(titulos))
				egresso.setTitulo(titulos.get(0));
			
			buscarOutrasParticipaçõesNoPrograma(egresso.getAddDiscente().getIdPessoa());
		}
		
	}
	
	private void buscarOutrasParticipaçõesNoPrograma(long idPessoa) {
		
		participacoes = new ArrayList<>();
		
		Map<Long, AddDiscente> mapaDiscente = getDao(AddDiscenteDao.class).findParticipacoesDiscenteByPessoaPrograma(programa.getId(), idPessoa);
		Map<Long, AddDocente> mapaDocente = getDao(AddDocenteDao.class).findParticipacoesDocenteByPessoaPrograma(programa.getId(), idPessoa);
		Map<Long, AddPosDoc> mapaPosDoc = getDao(AddPosDocDao.class).findParticipacoesPosDocByPessoaPrograma(programa.getId(), idPessoa);
		Map<Long, AddParticipanteExterno> mapaParticipante = getDao(AddParticipanteExternoDao.class).findParticipacoesParticipanteByPessoaPrograma(programa.getId(), idPessoa);
		
		for (Long idDiscente : mapaDiscente.keySet()) {
			AddDiscente addDiscente = mapaDiscente.get(idDiscente);
			String nome = "Discente (" + addDiscente.getNmGrauAcademico() + ")";
			String periodo = addDiscente.getSituacao() + " - " + CalendarUtil.formatDate(addDiscente.getDataSituacao());
			participacoes.add(new Pair<>(nome, periodo));
		}
		
		for (Long idDocente : mapaDocente.keySet()) {
			AddDocente addDocente = mapaDocente.get(idDocente);
			addDocente.setCategorias(getGenericDao().findByField(AddCategoriaDocente.class, "addDocente.id", addDocente.getId(), "dataInicio", "ASC"));
			for (AddCategoriaDocente cat : addDocente.getCategorias()) {
				String nome = "Docente (" + cat.getDenominacao() + ")";
				String periodo = "";
				if(cat.getDataInicio() != null || cat.getDataFim() != null)
					periodo = CalendarUtil.formatDate(cat.getDataInicio()) +
								(cat.getDataFim() != null ? " a " + CalendarUtil.formatDate(cat.getDataFim()) : "");
				participacoes.add(new Pair<>(nome, periodo));
			}
		}
		
		for (Long idParticipante : mapaParticipante.keySet()) {
			AddParticipanteExterno addParticipante = mapaParticipante.get(idParticipante);
			addParticipante.setTiposParticipacao(getGenericDao().findByField(AddTipoParticipacao.class, "addParticipante.id", addParticipante.getId(), "dataInicio", "ASC"));
			for (AddTipoParticipacao tipo : addParticipante.getTiposParticipacao()) {
				String nome = "Participante Externo (" + tipo.getTipoParticipacao() + ")";
				String periodo = "";
				if(tipo.getDataInicio() != null || tipo.getDataFim() != null)
					periodo = CalendarUtil.formatDate(tipo.getDataInicio()) + 
								(tipo.getDataFim() != null ? " a " +  CalendarUtil.formatDate(tipo.getDataFim()) : "");
				participacoes.add(new Pair<>(nome, periodo));
			}
		}
		
		for (Long idPosDoc : mapaPosDoc.keySet()) {
			AddPosDoc addPosDoc = mapaPosDoc.get(idPosDoc);
			String nome = "Pós-Doc";
			String periodo = CalendarUtil.formatDate(addPosDoc.getDataInicioPosDoc()) +
							(addPosDoc.getDataFimPosDoc() != null ? " a " +  CalendarUtil.formatDate(addPosDoc.getDataFimPosDoc()) : "");
			participacoes.add(new Pair<>(nome, periodo));
		}
		
		System.out.println();
		
	}

	public EgressoIndicacaoDto getEgresso() {
		return egresso;
	}

	public void setEgresso(EgressoIndicacaoDto egresso) {
		this.egresso = egresso;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}
	
	public List<Pair<String, String>> getParticipacoes() {
		return participacoes;
	}

	public void setParticipacoes(List<Pair<String, String>> participacoes) {
		this.participacoes = participacoes;
	}

	public int getAno() {
		if (ValidatorUtil.isNotEmpty(egresso) && ValidatorUtil.isNotEmpty(egresso.getAddDiscente()))
			return CalendarUtil.getAno(egresso.getAddDiscente().getDataSituacao());
		
		return 0;
	}

	public IndicacaoDestaqueEgresso getIndicacao() {
		return indicacao;
	}

	public void setIndicacao(IndicacaoDestaqueEgresso indicacao) {
		this.indicacao = indicacao;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

}
