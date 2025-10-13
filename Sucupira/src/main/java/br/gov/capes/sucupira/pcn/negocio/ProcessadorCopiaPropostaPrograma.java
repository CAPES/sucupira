package br.gov.capes.sucupira.pcn.negocio;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Future;

import javax.annotation.Resource;
import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.pcn.dao.AssociacaoCursoDao;
import br.gov.capes.sucupira.pcn.dao.CalendarioCursosNovosDao;
import br.gov.capes.sucupira.pcn.dao.PropostaCursoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaDisciplinaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaDocenteDisciplinaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProducaoAutorDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProducaoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProjetoPesquisaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaQuantProducaoDocenteDao;
import br.gov.capes.sucupira.pcn.dominio.AssociacaoCurso;
import br.gov.capes.sucupira.pcn.dominio.CalendarioCursosNovos;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCaracterizacao;
import br.gov.capes.sucupira.pcn.dominio.PropostaConteudoMetadado;
import br.gov.capes.sucupira.pcn.dominio.PropostaContextualizacao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteProjeto;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaItemValorProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaLinhaPesquisa;
import br.gov.capes.sucupira.pcn.dominio.PropostaPolo;
import br.gov.capes.sucupira.pcn.dominio.PropostaProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaProducaoAutor;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaProjetoPesquisa;
import br.gov.capes.sucupira.pcn.dominio.PropostaQuantProducaoDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorCopiaPropostaPrograma extends ProcessadorSucupira {

	@Resource
    private SessionContext sessionContext;
	
	@Inject
    private BoundSessionContext boundSessionContext;
	
	@Inject
	private CalendarioCursosNovosDao daoCalendario;
	
	@Asynchronous
	public Future<PropostaPrograma> copiarProposta(PropostaPrograma p, UsuarioSucupira usuario) throws NegocioException, DAOException {
		try {
			activateSessionContext();
			
			validate(p);
			
			String emailPrincipalUsuarioLogado = getDao(CorreioEletronicoDao.class).findEmailPrincipal(usuario.getId());
			
			PropostaPrograma novaProposta = copiaProposta(p);
			
			copiaPropostaInstituicaoEnsino(p, novaProposta);
			
			copiaPropostaPolo(p, novaProposta);
			
			Map<PropostaAreaConcentracao,PropostaAreaConcentracao> mapaPropArea = copiaPropostaAreaConcentracao(p, novaProposta);
			
			Map<PropostaLinhaPesquisa,PropostaLinhaPesquisa> mapaPropLinha = copiaPropostaLinha(p, novaProposta, mapaPropArea);
			
			Map<PropostaCurso,PropostaCurso> mapaPropCurso = copiaPropostaCurso(p, novaProposta, mapaPropArea);
			
			Map<PropostaAreaConcCurso, PropostaAreaConcCurso> mapaPropAreaCurso =  copiaPropostaAreaCurso(p, novaProposta, mapaPropArea, mapaPropCurso);
			
			Map<PropostaDocente,PropostaDocente> mapaPropDocente = copiaPropostaDocente(p, novaProposta);
			
			Map<PropostaDisciplina,PropostaDisciplina> mapaPropDisciplina = copiaPropostaDisciplina(p, mapaPropCurso, mapaPropAreaCurso);
			
			copiaPropostaDocenteDisciplina(p, mapaPropDocente, mapaPropDisciplina);
			
			copiaPropostaProjeto(p, novaProposta, mapaPropLinha, mapaPropDocente);
			
			//copiaPropostaProducao(p, mapaPropDocente);
			
			copiaPropostaConteudoMetadado(p, novaProposta);
			
			copiaPropostaCaracterizacao(p, novaProposta);
			
			copiaPropostaContextualizacao(p, novaProposta);
			
			enviarEmailSucesso(p, emailPrincipalUsuarioLogado, novaProposta);
			
			return new AsyncResult<PropostaPrograma>(novaProposta);
		} catch(Exception e) {
			throw e;
		} finally {
			deactivateSessionContext();
		}
			
	}

	private void enviarEmailSucesso(PropostaPrograma p, String emailPrincipalUsuarioLogado,
			PropostaPrograma novaProposta) {
		String textoEmail = "Prezado(a) coordenador(a) de proposta,<br><br>" +
				"sua solicitação de cópia a partir da proposta de número %s foi finalizada com sucesso, " +
				"gerando como resultado a proposta %s, a qual se encontra disponível na listagem de propostas.";
		
		enviarEmail(emailPrincipalUsuarioLogado, "Cópia de Proposta de Programa", String.format(textoEmail, p.getNumeroAno(), novaProposta.getNumeroAno()));
	}

	private void copiaPropostaCaracterizacao(PropostaPrograma p, PropostaPrograma novaProposta) throws DAOException {
		PropostaCaracterizacao caracterizacao = getGenericDao().findByExactField(PropostaCaracterizacao.class, "proposta.id", p.getId());
		if (ValidatorUtil.isNotEmpty(caracterizacao)){
			
			PropostaCaracterizacao novaCaracterizacao = CloneUtil.clone(caracterizacao);
			novaCaracterizacao.setId(0);
			novaCaracterizacao.setProposta(novaProposta);
			
			save(novaCaracterizacao);
		}
	}
	
	private void copiaPropostaContextualizacao(PropostaPrograma p, PropostaPrograma novaProposta) throws DAOException {
		
		PropostaContextualizacao contextualizacao = getGenericDao().findByExactField(PropostaContextualizacao.class, "proposta.id", p.getId());
		
		if (ValidatorUtil.isNotEmpty(contextualizacao)){
			
			PropostaContextualizacao novaContextualizacao = CloneUtil.clone(contextualizacao);
			novaContextualizacao.setId(0);
			novaContextualizacao.setProposta(novaProposta);
			
			save(novaContextualizacao);
		}
	}

	private void copiaPropostaConteudoMetadado(PropostaPrograma p, PropostaPrograma novaProposta) throws DAOException {
		List<PropostaConteudoMetadado> listaPropConteudo = getGenericDao().findByField(PropostaConteudoMetadado.class, "proposta.id", p.getId());
		
		if (ValidatorUtil.isNotEmpty(listaPropConteudo)){
			
			for (PropostaConteudoMetadado propConteudo : listaPropConteudo){
				
				PropostaConteudoMetadado novaPropConteudo = CloneUtil.clone(propConteudo);
				novaPropConteudo.setId(0);
				novaPropConteudo.setProposta(novaProposta);
				
				save(novaPropConteudo);
			}
		}
	}

	private void copiaPropostaProducao(PropostaPrograma p, Map<PropostaDocente, PropostaDocente> mapaPropDocente)
			throws DAOException {
		List<PropostaProducao> listaPropProducao = getDao(PropostaProducaoDao.class).findProducoesProjetadoByProposta(p.getId());
		
		if (ValidatorUtil.isNotEmpty(listaPropProducao)){
			Map<Long, List<PropostaItemValorProducao>> listaItemProducao = getDao(PropostaProducaoDao.class).findValoresItensByidsProducoes(listaPropProducao);
			Map<PropostaProducao, List<PropostaProducaoAutor>> listaProducaoAutor = getDao(PropostaProducaoAutorDao.class).findByPropostaProducao(listaPropProducao);
			
			
			for (PropostaProducao propProducao : listaPropProducao){
				
				PropostaProducao novaProducao = CloneUtil.clone(propProducao);
				novaProducao.setId(0);
				novaProducao.setDocente(mapaPropDocente.get(propProducao.getDocente()));
				
				save(novaProducao);
				
				if (listaItemProducao.containsKey(propProducao.getId())){
					
					for (PropostaItemValorProducao itemProducao : listaItemProducao.get(propProducao.getId())){
						
						PropostaItemValorProducao novaItemProducao = CloneUtil.clone(itemProducao);
						novaItemProducao.setId(0);
						novaItemProducao.setProducao(novaProducao);
						
						save(novaItemProducao);
					}
				}
				
				if (listaProducaoAutor.containsKey(propProducao)){
					
					for (PropostaProducaoAutor producaoAutor : listaProducaoAutor.get(propProducao)){
						
						PropostaProducaoAutor novaProducaoAutor = CloneUtil.clone(producaoAutor);
						novaProducaoAutor.setId(0);
						novaProducaoAutor.setPropostaProducao(novaProducao);
						
						save(novaProducaoAutor);
					}
				}
				
			}
		}
	}

	private void copiaPropostaProjeto(PropostaPrograma p, PropostaPrograma novaProposta,
			Map<PropostaLinhaPesquisa, PropostaLinhaPesquisa> mapaPropLinha,
			Map<PropostaDocente, PropostaDocente> mapaPropDocente) throws DAOException {
		List<PropostaProjetoPesquisa> listaPropProjeto = getDao(PropostaProjetoPesquisaDao.class).findByProposta(p.getId());
		Map<PropostaProjetoPesquisa,List<PropostaDocenteProjeto>> mapaPropostaDocProj = getDao(PropostaProjetoPesquisaDao.class).findPropostaDocenteProjetoByPropostaPrograma(p.getId());
		
		if (ValidatorUtil.isNotEmpty(listaPropProjeto)){
			for (PropostaProjetoPesquisa propProjeto : listaPropProjeto){
				
				PropostaProjetoPesquisa novaProjeto = propProjeto.clone();
				novaProjeto.setId(0);
				novaProjeto.setPropostaPrograma(novaProposta);
				novaProjeto.setPropostaLinha(mapaPropLinha.get(propProjeto.getPropostaLinha()));
				
				save(novaProjeto);
				
				if (mapaPropostaDocProj.containsKey(propProjeto)){
					for(PropostaDocenteProjeto docenteProjeto : mapaPropostaDocProj.get(propProjeto)){
						
						PropostaDocenteProjeto novaDocenteProjeto = CloneUtil.clone(docenteProjeto);
						novaDocenteProjeto.setId(0);
						novaDocenteProjeto.setPropostaPrograma(novaProposta);
						novaDocenteProjeto.setPropostaProjeto(novaProjeto);
						novaDocenteProjeto.setPropostaDocente(mapaPropDocente.get(docenteProjeto.getPropostaDocente()));
						
						save(novaDocenteProjeto);
					}
				}
			}
		}
	}

	private void copiaPropostaDocenteDisciplina(PropostaPrograma p, Map<PropostaDocente, PropostaDocente> mapaPropDocente,
			Map<PropostaDisciplina, PropostaDisciplina> mapaPropDisciplina) throws DAOException {
		List<PropostaDocenteDisciplina> listaPropDocenteDisciplina = getDao(PropostaDocenteDisciplinaDao.class).findByProposta(p.getId());
		
		if (ValidatorUtil.isNotEmpty(listaPropDocenteDisciplina)){
			for (PropostaDocenteDisciplina propDocDisc : listaPropDocenteDisciplina){
				
				PropostaDocenteDisciplina novaDocenteDisciplina = CloneUtil.clone(propDocDisc);
				novaDocenteDisciplina.setId(0);
				novaDocenteDisciplina.setPropostaDisciplina(mapaPropDisciplina.get(propDocDisc.getPropostaDisciplina()));
				novaDocenteDisciplina.setPropostaDocente(mapaPropDocente.get(propDocDisc.getPropostaDocente()));
				
				save(novaDocenteDisciplina);
			}
		}
	}

	private Map<PropostaDisciplina,PropostaDisciplina> copiaPropostaDisciplina(PropostaPrograma p, Map<PropostaCurso, PropostaCurso> mapaPropCurso,
			Map<PropostaAreaConcCurso, PropostaAreaConcCurso> mapaPropAreaCurso) throws DAOException {
		
		Map<PropostaDisciplina,PropostaDisciplina> mapaPropDisciplina = new HashMap<PropostaDisciplina,PropostaDisciplina>();
		
		List<PropostaDisciplina> listaPropDisciplina = getDao(PropostaDisciplinaDao.class).findByProposta(p.getId());
		Map<PropostaDisciplina,List<PropostaAreaConcDisciplina>> mapaAreaDisciplina = getDao(PropostaDisciplinaDao.class).findPropostaAreaDisciplinaByPropostaPrograma(p.getId());
		
		if (ValidatorUtil.isNotEmpty(listaPropDisciplina)){
			for (PropostaDisciplina propDisciplina : listaPropDisciplina) {
				
				PropostaDisciplina novaPropDisciplina = propDisciplina.clone();
				novaPropDisciplina.setId(0);
				novaPropDisciplina.setDocentesDiciplina(null);
				novaPropDisciplina.setAreasDisciplina(null);
				novaPropDisciplina.setPropostaCurso(mapaPropCurso.get(propDisciplina.getPropostaCurso()));
				
				save(novaPropDisciplina);
				
				mapaPropDisciplina.put(propDisciplina, novaPropDisciplina);
				
			}
		}
		
		for (Entry<PropostaDisciplina,PropostaDisciplina> pares : mapaPropDisciplina.entrySet()){
			if (mapaAreaDisciplina.containsKey(pares.getKey())){
				for (PropostaAreaConcDisciplina areaDisciplina : mapaAreaDisciplina.get(pares.getKey())){
					
					PropostaAreaConcDisciplina novaAreaDisciplina = CloneUtil.clone(areaDisciplina);
					novaAreaDisciplina.setId(0);
					novaAreaDisciplina.setPropostaDisciplina(pares.getValue());
					novaAreaDisciplina.setPropostaCurso(mapaPropCurso.get(areaDisciplina.getPropostaCurso()));
					novaAreaDisciplina.setAreaConcCurso(mapaPropAreaCurso.get(areaDisciplina.getAreaConcCurso()));
					
					save(novaAreaDisciplina);
				}
			}
		}
		
		return mapaPropDisciplina;
	}

	private Map<PropostaLinhaPesquisa, PropostaLinhaPesquisa> copiaPropostaLinha(PropostaPrograma p, PropostaPrograma novaProposta,
			Map<PropostaAreaConcentracao, PropostaAreaConcentracao> mapaPropArea) throws DAOException {
		
		Map<PropostaLinhaPesquisa,PropostaLinhaPesquisa> mapaPropLinha = new HashMap<PropostaLinhaPesquisa,PropostaLinhaPesquisa>();
		List<PropostaLinhaPesquisa> listaPropostaLinha = getGenericDao().findByField(PropostaLinhaPesquisa.class, "propostaPrograma.id", p.getId());
		if (ValidatorUtil.isNotEmpty(listaPropostaLinha)){
			
			for (PropostaLinhaPesquisa propLinha : listaPropostaLinha){
				
				PropostaLinhaPesquisa novaPropLinha = CloneUtil.clone(propLinha);
				novaPropLinha.setId(0);
				novaPropLinha.setPropostaPrograma(novaProposta);
				novaPropLinha.setAreaConcentracao(mapaPropArea.get(propLinha.getAreaConcentracao()));
				
				save(novaPropLinha);
				
				mapaPropLinha.put(propLinha, novaPropLinha);
			}
		}
		
		return mapaPropLinha;
	}

	private Map<PropostaDocente, PropostaDocente> copiaPropostaDocente(PropostaPrograma p, PropostaPrograma novaProposta) throws DAOException {
		
		Map<PropostaDocente,PropostaDocente> mapaPropDocente = new HashMap<PropostaDocente,PropostaDocente>();
		List<PropostaDocente> listaPropostaDocente = getGenericDao().findByField(PropostaDocente.class, "propostaPrograma.id", p.getId());
		Map<PropostaDocente,List<PropostaQuantProducaoDocente>> mapaQuantProducao = getDao(PropostaQuantProducaoDocenteDao.class).findByPropostaPrograma(p.getId());
		
		if (ValidatorUtil.isNotEmpty(listaPropostaDocente)){
			
			for (PropostaDocente propDocente : listaPropostaDocente){
				PropostaDocente novaPropostaDocente = propDocente.clone();
				novaPropostaDocente.setId(0);
				novaPropostaDocente.setPropostaPrograma(novaProposta);
				
				save(novaPropostaDocente);
				
				mapaPropDocente.put(propDocente,novaPropostaDocente);
				
				if (mapaQuantProducao.containsKey(propDocente)){
					
					for (PropostaQuantProducaoDocente quantProducao : mapaQuantProducao.get(propDocente)){
						
						PropostaQuantProducaoDocente novaQuantProducao = CloneUtil.clone(quantProducao);
						novaQuantProducao.setId(0);
						novaQuantProducao.setPropostaDocente(novaPropostaDocente);
						
						save(novaQuantProducao);
					}
				}
			}
		}
		
		return mapaPropDocente;
	}

	private Map<PropostaAreaConcentracao, PropostaAreaConcentracao> copiaPropostaAreaConcentracao(PropostaPrograma p, PropostaPrograma novaProposta) throws DAOException {
		
		Map<PropostaAreaConcentracao,PropostaAreaConcentracao> mapaPropArea = new HashMap<PropostaAreaConcentracao,PropostaAreaConcentracao>();
		List<PropostaAreaConcentracao> listaAreaConcentracao = getGenericDao().findByField(PropostaAreaConcentracao.class, "propostaPrograma.id", p.getId());
		if(ValidatorUtil.isNotEmpty(listaAreaConcentracao)){
			
			for(PropostaAreaConcentracao propArea : listaAreaConcentracao){
				PropostaAreaConcentracao novaPropostaArea = CloneUtil.clone(propArea);
				novaPropostaArea.setId(0);
				novaPropostaArea.setPropostaPrograma(novaProposta);
				save(novaPropostaArea);
				mapaPropArea.put(propArea,novaPropostaArea);
			}
		}
		
		return mapaPropArea;
	}

	private Map<PropostaAreaConcCurso, PropostaAreaConcCurso> copiaPropostaAreaCurso(PropostaPrograma p, PropostaPrograma novaProposta, 
			Map<PropostaAreaConcentracao,PropostaAreaConcentracao> mapaPropArea, Map<PropostaCurso, PropostaCurso> mapaPropCurso) throws DAOException{
		
		Map<PropostaAreaConcCurso, PropostaAreaConcCurso> mapaPropAreaCurso = new HashMap<PropostaAreaConcCurso, PropostaAreaConcCurso>();
		Map<Long,List<PropostaAreaConcCurso>> mapaAreaCurso = getDao(PropostaCursoDao.class).findPropostaAreaConcCursoByProposta(p.getId());
		
		for (Entry<Long,List<PropostaAreaConcCurso>> pares : mapaAreaCurso.entrySet()){
			PropostaCurso antigaPropostaCurso = new PropostaCurso();
			antigaPropostaCurso.setId(pares.getKey());
			PropostaCurso novaPropostaCurso = mapaPropCurso.get(antigaPropostaCurso);
			
			for (PropostaAreaConcCurso propAreaCurso : pares.getValue()){
				
				PropostaAreaConcCurso novaPropAreaCurso = CloneUtil.clone(propAreaCurso);
				novaPropAreaCurso.setId(0);
				novaPropAreaCurso.setPropostaCurso(novaPropostaCurso);
				novaPropAreaCurso.setPropostaPrograma(novaProposta);
				novaPropAreaCurso.setPropostaArea(mapaPropArea.get(propAreaCurso.getPropostaArea()));
				
				save(novaPropAreaCurso);
				
				mapaPropAreaCurso.put(propAreaCurso, novaPropAreaCurso);
			}
			
		}
		
		return mapaPropAreaCurso;
	}
	
	private Map<PropostaCurso, PropostaCurso> copiaPropostaCurso(PropostaPrograma p, PropostaPrograma novaProposta, 
			Map<PropostaAreaConcentracao,PropostaAreaConcentracao> mapaPropArea) throws DAOException {
		
		Map<PropostaCurso,PropostaCurso> mapaPropCurso = new HashMap<PropostaCurso,PropostaCurso>();
		
		List<PropostaCurso> listaPropostaCurso = getGenericDao().findByField(PropostaCurso.class, "propostaPrograma.id", p.getId());
		Map<PropostaCurso,List<AssociacaoCurso>> mapaAssociacao = getDao(AssociacaoCursoDao.class).findByPropostaPrograma(p.getId());
		Map<Long,List<PropostaAreaConcCurso>> mapaAreaCurso = getDao(PropostaCursoDao.class).findPropostaAreaConcCursoByProposta(p.getId());
		
		if (ValidatorUtil.isNotEmpty(listaPropostaCurso)){
			
			for (PropostaCurso propCurso : listaPropostaCurso){
				PropostaCurso novaPropostaCurso = propCurso.clone();
				novaPropostaCurso.setId(0);
				novaPropostaCurso.setAreasCurso(null);
				novaPropostaCurso.setPropostaPrograma(novaProposta);
				
				save(novaPropostaCurso);
				
				if (mapaAssociacao.containsKey(propCurso)){
					for (AssociacaoCurso ass : mapaAssociacao.get(propCurso)){
						
						AssociacaoCurso novaAssociacao = CloneUtil.clone(ass);
						novaAssociacao.setId(0);
						novaAssociacao.setPropostaCurso(novaPropostaCurso);
						
						save(novaAssociacao);
					}
				}
				
				mapaPropCurso.put(propCurso, novaPropostaCurso);
			}
		}
		
		return mapaPropCurso;
	}

	private void copiaPropostaInstituicaoEnsino(PropostaPrograma p, PropostaPrograma novaProposta) throws DAOException {
		
		List<PropostaInstituicaoEnsino> listaPropostaIes = getGenericDao().findByField(PropostaInstituicaoEnsino.class,"proposta.id",p.getId());
		if (ValidatorUtil.isNotEmpty(listaPropostaIes)){
			for (PropostaInstituicaoEnsino pIes : listaPropostaIes){
				PropostaInstituicaoEnsino novaPropostaIes = pIes.clone();
				novaPropostaIes.setId(0);
				novaPropostaIes.setProposta(novaProposta);
				save(novaPropostaIes);
			}
		}
	}
	
	private void copiaPropostaPolo(PropostaPrograma p, PropostaPrograma novaProposta) throws DAOException {
		
		List<PropostaPolo> listaPolos = getGenericDao().findByField(PropostaPolo.class,"propostaPrograma.id",p.getId());
		if (ValidatorUtil.isNotEmpty(listaPolos)){
			for (PropostaPolo polo : listaPolos){
				PropostaPolo novaPropostaPolo = polo.clone();
				novaPropostaPolo.setId(0);
				novaPropostaPolo.setPropostaPrograma(novaProposta);
				save(novaPropostaPolo);
			}
		}
	}

	private PropostaPrograma copiaProposta(PropostaPrograma p) throws DAOException {
		PropostaPrograma novaProposta = getGenericDao().findByPrimaryKey(PropostaPrograma.class, p.getId());
		
		CalendarioCursosNovos calendarioModalidade = null;
		if (p.getModalidade().isAcademica())
			calendarioModalidade = daoCalendario.findCalendarioCursosNovosAcademicoVigente();
		else if (p.getModalidade().isProfissional())
			calendarioModalidade = daoCalendario.findCalendarioCursosNovosProfissionalVigente();
		
		getGenericDao().detach(novaProposta);
		getGenericDao().detach(novaProposta.getSituacao());
		getGenericDao().detach(novaProposta.getStatusAdmissibilidade());
		novaProposta.setId(0);
		novaProposta.setNumero(getDao(PropostaProgramaDao.class).getNextNumeroProposta());
		novaProposta.setAno(CalendarUtil.getAnoAtual());
		novaProposta.setCalendario(new CalendarioEvento(calendarioModalidade.getId()));
		novaProposta.setDataCadastro(new Date());
		novaProposta.setSituacao(null);
		novaProposta.setPropostasCurso(null);
		novaProposta.setHistorico(null);
		novaProposta.setStatusAdmissibilidade(null);
		save(novaProposta);
		
		salvaSituacao(novaProposta);
		
		return novaProposta;
	}

	private void salvaSituacao(PropostaPrograma novaProposta) throws DAOException {
		PropostaSituacao situacao = new PropostaSituacao();
		situacao.setDescricao("Cadastro da Proposta de Programa");
		situacao.setDataCadastro(novaProposta.getDataCadastro());
		situacao.setProposta(novaProposta);
		situacao.setPessoa(novaProposta.getPessoa());
		situacao.setTipo(getGenericDao().findByPrimaryKey(TipoSituacaoProposta.class, TipoSituacaoProposta.EM_PREENCHIMENTO));
		save(situacao);
		
		getGenericDao().updateField(PropostaPrograma.class, novaProposta.getId(), "situacao.id", situacao.getId());
		
		novaProposta.setSituacao(situacao);
	}
	
	private void validate(PropostaPrograma p) throws NegocioException{
		
		if (ValidatorUtil.isEmpty(p.getModalidade()))
			throw new NegocioException("A proposta "+p.getNumeroAno()+" não apresenta as informações necessárias para cópia dos dados.");
			
		CalendarioCursosNovos calendarioModalidade = null;
		
		if (p.getModalidade().isAcademica())
			calendarioModalidade = daoCalendario.findCalendarioCursosNovosAcademicoVigente();
		else if (p.getModalidade().isProfissional())
			calendarioModalidade = daoCalendario.findCalendarioCursosNovosProfissionalVigente();
		
		if (ValidatorUtil.isEmpty(calendarioModalidade))
			throw new NegocioException("Não há calendário de submissão APCN aberto para modalidade "+p.getModalidade().getNome()+".");
	}
	
	/**
	 * Ativa o contexto de sessão e seta o usuário logado na sessão
	 * @param usuario
	 */
	private void activateSessionContext() {
		boundSessionContext.associate(sessionContext.getContextData());
		boundSessionContext.activate();
	}
	
	/**
	 * Desativa o contexto de sessão
	 */
	private void deactivateSessionContext() {
		boundSessionContext.deactivate();
	}
}
