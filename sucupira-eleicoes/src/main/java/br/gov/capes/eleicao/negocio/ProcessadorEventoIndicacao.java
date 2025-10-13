package br.gov.capes.eleicao.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.ejb.Asynchronous;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;
import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.eleicao.dao.DefinirIndicaveisDao;
import br.gov.capes.eleicao.dao.DefinirPublicoDao;
import br.gov.capes.eleicao.dao.EventoIndicacaoDao;
import br.gov.capes.eleicao.dao.IndicarCoordenadorAreaDao;
import br.gov.capes.eleicao.dominio.Elegivel;
import br.gov.capes.eleicao.dominio.Eleitor;
import br.gov.capes.eleicao.dominio.EventoIndicacao;
import br.gov.capes.eleicao.dominio.GrupoElegivel;
import br.gov.capes.eleicao.dominio.GrupoEleitor;
import br.gov.capes.eleicao.dominio.Indicacao;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * 
 * @author Rafael Amorim
 * Processador responsável pelas operações do caso de uso de evento de indicação
 *
 */

@Stateless
@TransactionManagement(TransactionManagementType.BEAN)
public class ProcessadorEventoIndicacao  extends ProcessadorSucupira {
	
	@Inject
	private EventoIndicacaoDao dao;

	@Inject
    private BoundSessionContext boundSessionContext;
	
	@Resource
    private SessionContext sessionContext;
	
	private List<String> mensagensErro;
	
	
	/**
	 * Cadastra o evento, juntamente com seus eleitores e elegiveis
	 * @param evento
	 * @throws NegocioException
	 * @throws DAOException
	 */
	@Asynchronous
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public void cadastrar(EventoIndicacao evento, Long idUsuario)  throws Exception {
		mensagensErro = new ArrayList<>();
		
		validateCadastrarAlterar(evento);
		if (!mensagensErro.isEmpty()){
			enviarEmail(evento, mensagensErro, true, idUsuario);
			return;
		}
		
		evento.setDataCadastro(new Date());
		
		Map<Long, List<Long>> mapaGrupoElegiveisId = new HashMap<>();
		
		if (evento.getGruposElegiveis().isEmpty())
			//throw new NegocioException("É necessário adicionar pelo menos um indicável");
			mensagensErro.add("É necessário adicionar pelo menos um indicável");
			
		for (GrupoElegivel ge : evento.getGruposElegiveis()){			
			
			mapaGrupoElegiveisId.put(ge.getId(), new ArrayList<Long>());
			
			List<Long> lista = getDao(EventoIndicacaoDao.class).findIdsPessoasBySql(ge.getConsulta());
			if (lista == null)
//				throw new NegocioException("Erro no formato da consulta do(s) grupo(s) de indicáveis");
				mensagensErro.add("Erro no formato da consulta do(s) grupo(s) de indicáveis");
			else {
				for (Long id : lista){
					for (Long idMapa : mapaGrupoElegiveisId.keySet()){					
						if (mapaGrupoElegiveisId.get(idMapa).contains(id))
							//throw new NegocioException("A Pessoa com ID " + id + " foi adicionada mais de uma vez como Indicável no evento");
							mensagensErro.add("A Pessoa com ID " + id + " foi adicionada mais de uma vez como Indicável no evento");
					}
					
					mapaGrupoElegiveisId.get(ge.getId()).add(id);
				}
			}
			
		}
		
		Map<Long, List<Long>> mapaGrupoEleitoresId = new HashMap<>();
		
		if (evento.getGruposEleitor().isEmpty())
			//throw new NegocioException("É necessário adicionar pelo menos um eleitor");
			mensagensErro.add("É necessário adicionar pelo menos um eleitor");
		
		for (GrupoEleitor ge : evento.getGruposEleitor()){			
			
			mapaGrupoEleitoresId.put(ge.getId(), new ArrayList<Long>());
			
			List<Long> lista = dao.findIdsPessoasBySql(ge.getConsulta());
			if (lista == null)
				//throw new NegocioException("Erro no formato da consulta do(s) grupo(s) de Públicos Eleitores");
				mensagensErro.add("Erro no formato da consulta do(s) grupo(s) de Públicos Eleitores");
			else {
				for (Long id : lista){
					for (Long idMapa : mapaGrupoEleitoresId.keySet()){
						if (mapaGrupoEleitoresId.get(idMapa).contains(id))
							//throw new NegocioException("A Pessoa com ID " + id + " foi adicionada mais de uma vez como Público Eleitor no evento");
							mensagensErro.add("A Pessoa com ID " + id + " foi adicionada mais de uma vez como Público Eleitor no evento");
					}
					
					mapaGrupoEleitoresId.get(ge.getId()).add(id);
				}
			}
		}
		
		List<Elegivel> elegiveis = new ArrayList<>();
		List<Eleitor> eleitores = new ArrayList<>();
		
		for (Long idGrupo : mapaGrupoElegiveisId.keySet()){
			for (Long idPessoa : mapaGrupoElegiveisId.get(idGrupo)){
			
				Elegivel e = new Elegivel();
				
				e.setAtivo(true);
				e.setDataCadastro(new Date());
				e.setEventoIndicacao(evento);
				e.setGrupo(new GrupoElegivel());
				e.getGrupo().setId(idGrupo);
				e.setPessoa(new PessoaFisica(idPessoa));
				
				elegiveis.add(e);
			
			}
		}
		
		for (Long idGrupo : mapaGrupoEleitoresId.keySet()){
			for (Long idPessoa : mapaGrupoEleitoresId.get(idGrupo)){
				
				Eleitor e = new Eleitor();
				
				e.setAtivo(true);
				e.setDataCadastro(new Date());
				e.setEventoIndicacao(evento);
				e.setGrupo(new GrupoEleitor());
				e.getGrupo().setId(idGrupo);
				e.setPessoa(new PessoaFisica(idPessoa));
				
				eleitores.add(e);
				
			}
		}
		
		if (elegiveis.isEmpty())
			//throw new NegocioException("É necessário adicionar pelo menos um indicável");
			mensagensErro.add("É necessário adicionar pelo menos um indicável");			
		
		if (eleitores.isEmpty())
			//throw new NegocioException("É necessário adicionar pelo menos um eleitor");
			mensagensErro.add("É necessário adicionar pelo menos um eleitor");
		
		if (!mensagensErro.isEmpty()){
			enviarEmail(evento, mensagensErro, true, idUsuario);
			return;
		}
		
		boundSessionContext.associate(sessionContext.getContextData());
		boundSessionContext.activate();
		
		
		getInfoUsuario().newUsuario(getUsuarioLogado());


		try{
			if (mensagensErro.isEmpty())
				dao.copiarEvento(evento, elegiveis, eleitores);
		}catch (Exception e) {
			e.printStackTrace();
		}
		
		boundSessionContext.deactivate();
		
		enviarEmail(evento, mensagensErro, true, idUsuario);
		
		
	}
	
	/**
	 * Atualiza os grupos de elegiveis e eleitores atraves da funcionalidade de atualizar grupos
	 * @param evento
	 * @throws NegocioException
	 * @throws DAOException
	 */
	@Asynchronous
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public void atualizarGrupos(EventoIndicacao evento, Long idUsuario) throws NegocioException, DAOException{
		
		mensagensErro = new ArrayList<>();
		
		String[] campos = {"eventoIndicacao.id", "ativo"};
		Object[] valores = {evento.getId(), true};
		
		evento.setElegiveis(getGenericDao().findByFields(Elegivel.class, campos, valores));
		evento.setEleitores(getGenericDao().findByFields(Eleitor.class, campos, valores));
		
		if (dao.countByFields(Indicacao.class, campos, valores) > 0)
			//throw new NegocioException("Não foi possível atualizar os grupos, pois já existem indicações realizadas no evento.");
			mensagensErro.add("Não foi possível atualizar os grupos, pois já existem indicações realizadas no evento.");
		
		if (!mensagensErro.isEmpty()){
			enviarEmail(evento, mensagensErro, false, idUsuario);
			return;
		}
		
		List<Eleitor> eleitoresAdd = new ArrayList<>();
		List<Eleitor> eleitoresRec = new ArrayList<>();
		List<Eleitor> eleitoresRem = new ArrayList<>();
		
		List<Elegivel> elegiveisAdd = new ArrayList<>();
		List<Elegivel> elegiveisRec = new ArrayList<>();
		List<Elegivel> elegiveisRem = new ArrayList<>();
		
		atualizarGruposEleitores(evento, eleitoresAdd, eleitoresRec, eleitoresRem);
		atualizarGruposElegiveis(evento, elegiveisAdd, elegiveisRec, elegiveisRem);
		
		if (!mensagensErro.isEmpty()){
			enviarEmail(evento, mensagensErro, true, idUsuario);
			return;
		}
		
		List<Long> indicacoesRecuperados = new ArrayList<>();
		if (!eleitoresRec.isEmpty()){
			List<Long> idsRecuperados = new ArrayList<>();
			for (Eleitor e : eleitoresRec)
				idsRecuperados.add(e.getId());
			
			indicacoesRecuperados = getDao(IndicarCoordenadorAreaDao.class).findIdsByEleitores(idsRecuperados);
			
		}
		
		boundSessionContext.associate(sessionContext.getContextData());
		boundSessionContext.activate();
		
		getInfoUsuario().newUsuario(getUsuarioLogado());

		try{
			if (mensagensErro.isEmpty())
				dao.atualizarGrupos(evento, eleitoresAdd, eleitoresRec, eleitoresRem, elegiveisAdd, elegiveisRec, elegiveisRem, indicacoesRecuperados);
		}catch (Exception e) {
			e.printStackTrace();
		}
		
		boundSessionContext.deactivate();
		
		enviarEmail(evento, mensagensErro, true, idUsuario);
		
	}
	
	public void atualizarGruposEleitores(EventoIndicacao evento, List<Eleitor> eleitoresAdd, List<Eleitor> eleitoresRec, List<Eleitor> eleitoresRem) throws NegocioException, DAOException{
		
		List<Long> idsEleitoresRem = new ArrayList<>();
		
		//Lista com os ids de todos os grupos que ja estavam no evento
		List<Long> idsGrupos = new ArrayList<>();
		for (Eleitor e : evento.getEleitores()){
			if (!idsGrupos.contains(e.getGrupo().getId()))
				idsGrupos.add(e.getGrupo().getId());
		}
		
		//Lista com todos os grupos que ja estavam no evento
		List<GrupoEleitor> grupos = new ArrayList<>();
		for (Long id : idsGrupos){
			GrupoEleitor g = dao.findByPrimaryKey(GrupoEleitor.class, id);
			grupos.add(g);
		}
		
		List<Long> pessoasAtuais = new ArrayList<>();
		Map<Long, Long> mapaPessoaGrupo = new HashMap<>();
		for (GrupoEleitor g : grupos){
			List<Long> lista = dao.findIdsPessoasBySql(g.getConsulta());
			if (lista == null)
				//throw new NegocioException("Erro no formato da consulta do(s) grupo(s) de públicos eleitores");
				mensagensErro.add("Erro no formato da consulta do(s) grupo(s) de públicos eleitores");
			else {
				for (Long id : lista){
					if (pessoasAtuais.contains(id))
	//					throw new NegocioException("A Pessoa com ID " + id + " foi adicionada por mais de um grupo de Eleitores");
						mensagensErro.add("A Pessoa com ID " + id + " foi adicionada por mais de um grupo de Eleitores");
					else {
						pessoasAtuais.add(id);
						mapaPessoaGrupo.put(id, g.getId());
					}
				}
			}
		}
		
		List<Long> pessoasAntigas = new ArrayList<>();
		for (Eleitor e : evento.getEleitores()){
			pessoasAntigas.add(e.getPessoa().getId());
		}
		
		// Lista com eleitores do evento que estao inativos
		String[] campos = {"eventoIndicacao.id", "ativo"};
		Object[] valores = {evento.getId(), false};
		List<Eleitor> inativos = getGenericDao().findByFields(Eleitor.class, campos, valores);
		
		// Verifica pessoas a serem adicionadas
		for (Long idN : pessoasAtuais){
			
			boolean add = true;
			for (Long idA : pessoasAntigas){
				if (idA.longValue() == idN.longValue())
					add = false;
			}
			
			if (add){
				boolean novo = true;
				for (Eleitor ea : inativos){
					if (ea.getPessoa().getId() == idN){
						novo = false;
						ea.setAtivo(true);
						ea.setGrupo(new GrupoEleitor());
						ea.getGrupo().setId(mapaPessoaGrupo.get(idN));
						eleitoresRec.add(ea);
					}
				}
				
				if (novo){
					Eleitor e = new Eleitor();
					
					e.setAtivo(true);
					e.setEventoIndicacao(evento);
					e.setGrupo(new GrupoEleitor());
					e.getGrupo().setId(mapaPessoaGrupo.get(idN));
					e.setPessoa(new PessoaFisica(idN));				
					e.setDataCadastro(new Date());
					eleitoresAdd.add(e);
				}
			}
					
		}
		
		// Verifica pessoas a serem removidas
		for (Long idA : pessoasAntigas){
			
			boolean rem = true;
			for (Long idN : pessoasAtuais){
				if (idA.longValue() == idN.longValue())
					rem = false;
			}
			
			if (rem){
				for (Eleitor e : evento.getEleitores()){
					if (e.getPessoa().getId() == idA){
						e.setAtivo(false);
						eleitoresRem.add(e);
					}
				}
			}
			
		}
		
		
	}

	public void atualizarGruposElegiveis(EventoIndicacao evento, List<Elegivel> elegiveisAdd, List<Elegivel> elegiveisRec, List<Elegivel> elegiveisRem) throws NegocioException, DAOException{
		
		List<Long> idselegiveisRem = new ArrayList<>();
		
		//Lista com os ids de todos os grupos que ja estavam no evento
		List<Long> idsGrupos = new ArrayList<>();
		for (Elegivel e : evento.getElegiveis()){
			if (!idsGrupos.contains(e.getGrupo().getId()))
				idsGrupos.add(e.getGrupo().getId());
		}
		
		//Lista com todos os grupos que ja estavam no evento
		List<GrupoElegivel> grupos = new ArrayList<>();
		for (Long id : idsGrupos){
			GrupoElegivel g = dao.findByPrimaryKey(GrupoElegivel.class, id);
			grupos.add(g);
		}
		
		List<Long> pessoasAtuais = new ArrayList<>();
		Map<Long, Long> mapaPessoaGrupo = new HashMap<>();
		for (GrupoElegivel g : grupos){
			List<Long> lista = dao.findIdsPessoasBySql(g.getConsulta());
			if (lista == null)
//				throw new NegocioException("Erro no formato da consulta do(s) grupo(s) de indicáveis");
				mensagensErro.add("Erro no formato da consulta do(s) grupo(s) de indicáveis");
			else {
				for (Long id : lista){
					if (pessoasAtuais.contains(id))
	//					throw new NegocioException("A Pessoa com ID " + id + " foi adicionada por mais de um grupo de Indicáveis");
						mensagensErro.add("A Pessoa com ID " + id + " foi adicionada por mais de um grupo de Indicáveis");
					else {
						pessoasAtuais.add(id);
						mapaPessoaGrupo.put(id, g.getId());
					}
				}
			}
		}
		
		List<Long> pessoasAntigas = new ArrayList<>();
		for (Elegivel e : evento.getElegiveis()){
			pessoasAntigas.add(e.getPessoa().getId());
		}
		
		// Lista com elegiveis do evento que estao inativos
		String[] campos = {"eventoIndicacao.id", "ativo"};
		Object[] valores = {evento.getId(), false};
		List<Elegivel> inativos = getGenericDao().findByFields(Elegivel.class, campos, valores);
		
		// Verifica pessoas a serem adicionadas
		for (Long idN : pessoasAtuais){
			
			boolean add = true;
			for (Long idA : pessoasAntigas){
				if (idA.longValue() == idN.longValue())
					add = false;
			}
			
			if (add){
				boolean novo = true;
				for (Elegivel ea : inativos){
					if (ea.getPessoa().getId() == idN){
						novo = false;
						ea.setAtivo(true);
						ea.setGrupo(new GrupoElegivel());
						ea.getGrupo().setId(mapaPessoaGrupo.get(idN));
						elegiveisRec.add(ea);
					}
				}
				
				if (novo){
					Elegivel e = new Elegivel();
					
					e.setAtivo(true);
					e.setEventoIndicacao(evento);
					e.setGrupo(new GrupoElegivel());
					e.getGrupo().setId(mapaPessoaGrupo.get(idN));
					e.setPessoa(new PessoaFisica(idN));				
					e.setDataCadastro(new Date());
					elegiveisAdd.add(e);
				}
			}
					
		}
		
		// Verifica pessoas a serem removidas
		for (Long idA : pessoasAntigas){
			
			boolean rem = true;
			for (Long idN : pessoasAtuais){
				if (idA.longValue() == idN.longValue())
					rem = false;
			}
			
			if (rem){
				for (Elegivel e : evento.getElegiveis()){
					if (e.getPessoa().getId() == idA){
						e.setAtivo(false);
						elegiveisRem.add(e);
					}
				}
			}
			
		}
	}
	
	
	public void remover(EventoIndicacao evento) throws NegocioException, DAOException{
		
		validateRemover(evento);
		dao.remove(Elegivel.class, "eventoIndicacao.id", evento.getId());
		dao.remove(Eleitor.class, "eventoIndicacao.id", evento.getId());
		remove(evento);
		
	}
	
	@Asynchronous
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public void alterar(EventoIndicacao evento, Long idUsuario) throws NegocioException, DAOException{
		
		String[] campos = {"eventoIndicacao.id", "in_ativo"};
		Object[] valores = {evento.getId(), true};
		evento.setElegiveis(getGenericDao().findByFields(Elegivel.class, campos, valores));
		evento.setEleitores(getGenericDao().findByFields(Eleitor.class, campos, valores));
		mensagensErro = new ArrayList<>();

		validateCadastrarAlterar(evento);
		if (!mensagensErro.isEmpty()){
			enviarEmail(evento, mensagensErro, false, idUsuario);
			return;
		}
		
		List<Elegivel> elegiveisRemovidos = new ArrayList<>();
		List<Elegivel> elegiveisAdicionados = new ArrayList<>();
		List<Elegivel> elegiveisRecuperados = new ArrayList<>();
		
		List<Eleitor> eleitoresRemovidos = new ArrayList<>();
		List<Eleitor> eleitoresAdicionados = new ArrayList<>();
		List<Eleitor> eleitoresRecuperados = new ArrayList<>();
		
		// altera os elegiveis mas nao salva ainda
		alterarPessoasElegiveis(evento, elegiveisRemovidos, elegiveisAdicionados, elegiveisRecuperados);
		// altera os eleitores mas nao salva no banco
		alterarPessoasEleitores(evento, eleitoresRemovidos, eleitoresAdicionados, eleitoresRecuperados);

		if (!mensagensErro.isEmpty()){
			enviarEmail(evento, mensagensErro, true, idUsuario);
			return;
		}
		
		// salva os eleitores alterados
		List<Long> indicacoesRemovidas = new ArrayList<>();
		if (!eleitoresRemovidos.isEmpty()){
			List<Long> idsRemovidos = new ArrayList<>();
			for (Eleitor e : eleitoresRemovidos)
				idsRemovidos.add(e.getId());
			
			indicacoesRemovidas = getDao(IndicarCoordenadorAreaDao.class).findIdsByEleitores(idsRemovidos);
			
		}
		
		List<Long> indicacoesRecuperados = new ArrayList<>();
		if (!eleitoresRecuperados.isEmpty()){
			List<Long> idsRecuperados = new ArrayList<>();
			for (Eleitor e : eleitoresRecuperados)
				idsRecuperados.add(e.getId());
			
			indicacoesRecuperados = getDao(IndicarCoordenadorAreaDao.class).findIdsByEleitores(idsRecuperados);
			
		}
		
		boundSessionContext.associate(sessionContext.getContextData());
		boundSessionContext.activate();
		
		getInfoUsuario().newUsuario(getUsuarioLogado());

		try{
			if (mensagensErro.isEmpty())
				dao.alterarEvento(evento, elegiveisRemovidos, elegiveisAdicionados, elegiveisRecuperados, eleitoresRemovidos, eleitoresAdicionados, eleitoresRecuperados, indicacoesRemovidas, indicacoesRecuperados);
		}catch (Exception e) {
			e.printStackTrace();
		}
		
		boundSessionContext.deactivate();
		
		enviarEmail(evento, mensagensErro, true, idUsuario);
		
	}
	
	public void alterarPessoasElegiveis(EventoIndicacao evento, List<Elegivel> removidos, List<Elegivel> adicionados, List<Elegivel> recuperados) throws NegocioException, DAOException{
		
		//Lista com os ids de todos os grupos que ja estavam no evento
		List<Long> gruposAntigos = new ArrayList<>();
		for (Elegivel e : evento.getElegiveis()){
			if (!gruposAntigos.contains(e.getGrupo().getId()))
				gruposAntigos.add(e.getGrupo().getId());
		}
		
		List<Long> gruposAdicionados = new ArrayList<>();
		List<Long> gruposRemovidos = new ArrayList<>();
		
		// Verifica os novos grupos
		for (GrupoElegivel ge : evento.getGruposElegiveis()){
			boolean novo = true;
			for (Long idAntigo : gruposAntigos){
				if (ge.getId() == idAntigo)
					novo = false;
			}
			
			if (novo)
				gruposAdicionados.add(ge.getId());
		}
		
		// Verifica os grupos removidos
		for (Long idAntigo : gruposAntigos){
			boolean removido = true;
			for (GrupoElegivel ge : evento.getGruposElegiveis()){
				if (ge.getId() == idAntigo)
					removido = false;
			}
			
			if (removido)
				gruposRemovidos.add(idAntigo);
		}
		
		// Lista dos ids dos elegiveis atuais no evento
		List<Long> idsElegiveisAntigo = new ArrayList<>();
		for (Elegivel e : evento.getElegiveis())
			idsElegiveisAntigo.add(e.getPessoa().getId());
		
				
		// Remover as pessoas do evento
		List<Long> idsPessoasRemovidas = new ArrayList<>();
		
		if (!isEmpty(gruposRemovidos))
			removidos.addAll(getDao(DefinirIndicaveisDao.class).findElegiveisByIdGruposEvento(gruposRemovidos, evento.getId()));
		
		for (Elegivel e : removidos){
			
			e.setAtivo(false);
			e.setEventoIndicacao(evento);
			idsPessoasRemovidas.add(e.getPessoa().getId());
			
		}
		
		// Adicionar as novas pessoas no evento
		Map<Long, List<Long>> mapaGrupoElegiveisId = new HashMap<>();
		
		for (GrupoElegivel ge : evento.getGruposElegiveis()){			
			if (gruposAdicionados.contains(ge.getId())){
				
				mapaGrupoElegiveisId.put(ge.getId(), new ArrayList<Long>());
				
				List<Long> lista = dao.findIdsPessoasBySql(ge.getConsulta());
				if (lista == null){
//					throw new NegocioException("Erro no formato da consulta do(s) grupo(s) de indicáveis");
					mensagensErro.add("Erro no formato da consulta do(s) grupo(s) de indicáveis");
					break;
				} else {
				
					for (Long id : lista){
						for (Long idMapa : mapaGrupoElegiveisId.keySet()){
							if (mapaGrupoElegiveisId.get(idMapa).contains(id))
	//							throw new NegocioException("A Pessoa com ID " + id + " foi adicionada por mais de um grupo de Elegíveis");
								mensagensErro.add("A Pessoa com ID " + id + " foi adicionada por mais de um grupo de Elegíveis");
						}
						
						if (idsElegiveisAntigo.contains(id) && !idsPessoasRemovidas.contains(id))
	//						throw new NegocioException("A Pessoa com ID " + id + " foi adicionada por mais de um grupo de Elegíveis");
							mensagensErro.add("A Pessoa com ID " + id + " foi adicionada por mais de um grupo de Elegíveis");
						
						mapaGrupoElegiveisId.get(ge.getId()).add(id);
					}
				}
			
			}
		}
		
		// Lista com elegiveis do evento que estao inativos
		String[] campos = {"eventoIndicacao.id", "ativo"};
		Object[] valores = {evento.getId(), false};
		List<Elegivel> inativos = getGenericDao().findByFields(Elegivel.class, campos, valores);
		
		for (Long idGrupo : mapaGrupoElegiveisId.keySet()){
			for (Long idPessoa : mapaGrupoElegiveisId.get(idGrupo)){
				
				boolean novo = true;
				for (Elegivel ea : inativos){
					if (ea.getPessoa().getId() == idPessoa){
						novo = false;
						ea.setAtivo(true);
						ea.setGrupo(new GrupoElegivel());
						ea.getGrupo().setId(idGrupo);
						recuperados.add(ea);
					}
				}
				
				if (novo){
					for (Elegivel ea : removidos){
						if (ea.getPessoa().getId() == idPessoa){
							novo = false;
							removidos.remove(ea);
							ea.setAtivo(true);
							ea.setGrupo(new GrupoElegivel());
							ea.getGrupo().setId(idGrupo);
							recuperados.add(ea);
							break;
						}
					}
				}
				
				if (novo){
					Elegivel e = new Elegivel();
					
					e.setAtivo(true);
					e.setEventoIndicacao(evento);
					e.setGrupo(new GrupoElegivel());
					e.getGrupo().setId(idGrupo);
					e.setPessoa(new PessoaFisica(idPessoa));				
					e.setDataCadastro(new Date());
					adicionados.add(e);
				}
			
			}
		}
		
		if (!removidos.isEmpty()){
			Object[] v = {evento.getId(), true};
			if (dao.countByFields(Indicacao.class, campos, v) > 0)
				//throw new NegocioException("Não é possível alterar os grupos de Indicáveis desse evento, pois já existem indicações realizadas no evento.");
				mensagensErro.add("Não é possível alterar os grupos de Indicáveis desse evento, pois já existem indicações realizadas no evento.");
		}
		
		
	}
	
	public void alterarPessoasEleitores(EventoIndicacao evento, List<Eleitor> removidos, List<Eleitor> adicionados, List<Eleitor> recuperados) throws NegocioException, DAOException{
		
		//Lista com os ids de todos os grupos que ja estavam no evento
		List<Long> gruposAntigos = new ArrayList<>();
		for (Eleitor e : evento.getEleitores()){
			if (!gruposAntigos.contains(e.getGrupo().getId()))
				gruposAntigos.add(e.getGrupo().getId());
		}
		
		List<Long> gruposAdicionados = new ArrayList<>();
		List<Long> gruposRemovidos = new ArrayList<>();
		
		// Verifica os novos grupos
		for (GrupoEleitor ge : evento.getGruposEleitor()){
			boolean novo = true;
			for (Long idAntigo : gruposAntigos){
				if (ge.getId() == idAntigo)
					novo = false;
			}
			
			if (novo)
				gruposAdicionados.add(ge.getId());
		}
		
		// Verifica os grupos removidos
		for (Long idAntigo : gruposAntigos){
			boolean removido = true;
			for (GrupoEleitor ge : evento.getGruposEleitor()){
				if (ge.getId() == idAntigo)
					removido = false;
			}
			
			if (removido)
				gruposRemovidos.add(idAntigo);
		}
		
		// Lista dos ids dos eleitores atuais no evento
		List<Long> idsEleitoresAntigo = new ArrayList<>();
		for (Eleitor e : evento.getEleitores())
			idsEleitoresAntigo.add(e.getPessoa().getId());
		
		
		// Remover as pessoas do evento
		List<Long> idsPessoasRemovidas = new ArrayList<>();
		
		if (!isEmpty(gruposRemovidos))
			removidos.addAll(getDao(DefinirPublicoDao.class).findPublicoByIdGruposEvento(gruposRemovidos, evento.getId()));
		
		for (Eleitor e : removidos){
			
			e.setAtivo(false);
			e.setEventoIndicacao(evento);
			idsPessoasRemovidas.add(e.getPessoa().getId());
			
		}
		
		// Adicionar as novas pessoas no evento
		Map<Long, List<Long>> mapaGrupoEleitoresId = new HashMap<>();
		
		for (GrupoEleitor ge : evento.getGruposEleitor()){			
			if (gruposAdicionados.contains(ge.getId())){
				
				mapaGrupoEleitoresId.put(ge.getId(), new ArrayList<Long>());
				
				List<Long> lista = dao.findIdsPessoasBySql(ge.getConsulta());
				if (lista == null){
//					throw new NegocioException("Erro no formato da consulta do(s) grupo(s) de público eleitores");
					mensagensErro.add("Erro no formato da consulta do(s) grupo(s) de público eleitores");
					break;
				} else {
				
					for (Long id : lista){
						for (Long idMapa : mapaGrupoEleitoresId.keySet()){
							if (mapaGrupoEleitoresId.get(idMapa).contains(id))
	//							throw new NegocioException("A Pessoa com ID \"" + id + "\" foi adicionada por mais de um grupo de Eleitores");
								mensagensErro.add("A Pessoa com ID \"" + id + "\" foi adicionada por mais de um grupo de Eleitores");
						}
						
						if (idsEleitoresAntigo.contains(id) && !idsPessoasRemovidas.contains(id))
	//						throw new NegocioException("A Pessoa com ID \"" + id + "\" foi adicionada por mais de um grupo de Eleitores");
							mensagensErro.add("A Pessoa com ID \"" + id + "\" foi adicionada por mais de um grupo de Eleitores");
						
						mapaGrupoEleitoresId.get(ge.getId()).add(id);
					}
				}
			}
		}
		
		// Lista com eleitores do evento que estao inativos
		String[] campos = {"eventoIndicacao.id", "ativo"};
		Object[] valores = {evento.getId(), false};
		List<Eleitor> inativos = getGenericDao().findByFields(Eleitor.class, campos, valores);
		
		
		for (Long idGrupo : mapaGrupoEleitoresId.keySet()){
			for (Long idPessoa : mapaGrupoEleitoresId.get(idGrupo)){
				
				// indica se o eleitor removido foi readicionado
				boolean reAdd = false;
				for (Eleitor e : removidos){
					if (e.getPessoa().getId() == idPessoa){
						removidos.remove(e);
						e.setAtivo(true);
						e.setGrupo(new GrupoEleitor());
						e.getGrupo().setId(idGrupo);
						recuperados.add(e);
						reAdd = true;
						break;
					}
				}
				
				if (!reAdd){
					boolean novo = true;
					for (Eleitor ea : inativos){
						if (ea.getPessoa().getId() == idPessoa){
							novo = false;
							ea.setAtivo(true);
							ea.setGrupo(new GrupoEleitor());
							ea.getGrupo().setId(idGrupo);
							recuperados.add(ea);
						}
					}
					
					if (novo){
						Eleitor e = new Eleitor();
						
						e.setAtivo(true);
						e.setEventoIndicacao(evento);
						e.setGrupo(new GrupoEleitor());
						e.getGrupo().setId(idGrupo);
						e.setPessoa(new PessoaFisica(idPessoa));				
						e.setDataCadastro(new Date());
						adicionados.add(e);
					}
				}
			}
		}
		
	}
	
	
	public void validateCadastrarAlterar(EventoIndicacao evento) throws NegocioException{
		
		if (evento.getId() == 0 && dao.countByField(EventoIndicacao.class, "nome", evento.getNome()) > 0)
			//throw new NegocioException("Já existe um evento cadastrado com o nome informado.");
			mensagensErro.add("Já existe um evento cadastrado com o nome informado.");
		
	}
	
	public void validateRemover(EventoIndicacao evento)  throws NegocioException{
		
		if (dao.countByField(Indicacao.class, "eventoIndicacao.id", evento.getId()) > 0)
			throw new NegocioException("Não é possível remover um evento que já tenha alguma indicação cadastrada no sistema.");
		
	}
	
	
	public void enviarEmail(EventoIndicacao evento, List<String> erros, boolean isCadastrar, long idUsuario){
		
		CorreioEletronico ce = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(idUsuario);
		String contato = ce.getDsCorreioEletronico();
		String op = (isCadastrar ? "Cadastro" : "Alteração");
		String assunto = op + " de Evento de Indicação de Coordenador de Área";
		String texto = "";
		
		if (erros.isEmpty()){
			texto = "A solicitação de " + op + " do Evento de Indicação de Coordenador de Área \"" + evento.getNome() + "\" foi realizada com sucesso!";
		} else {
			texto = "Não foi possível realizar a operação de " + op + " no Evento de Indicação de Coordenador de Área \"" + evento.getNome() + "\" devido o(s) seguinte(s) erro(s):<br>";
			for (String s : erros)
				texto += s + "<br>";
		}
		
		
		MailBody mailBody = new MailBody();
		mailBody.setEmail(contato);
		mailBody.setAssunto(assunto);
		mailBody.setMensagem(texto);
		serviceEmail.send(mailBody);
		
	}

}
