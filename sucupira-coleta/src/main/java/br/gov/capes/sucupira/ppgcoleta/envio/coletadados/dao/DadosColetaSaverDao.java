package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.dao;

import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.persistence.EntityManager;

import org.hibernate.Session;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.BancaExaminadora;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.FinanciadorProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProducaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBancaProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBolsaDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCategoriaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddCurso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDetalheProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscenteAfastamento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplina;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplinaContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplinaTurmaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocenteAfastamento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocenteMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddEgresso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciador;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProjeto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMembroProjeto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinterInstituicao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacaoTcc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducaoRelevante;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaSituacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPropostaPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTipoParticipacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTrabalhoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.FilaProcessamento;
import br.gov.capes.sucupira.ppgcoleta.envio.coletadados.util.DadosPersistenciaEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.coletadados.util.ECategoriaPersistenciaColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.ParametrosExecutorEnvioColeta;

/**
 * Responsável por persistir os dados do coleta
 * @author Jusabe Samuel
 */
public class DadosColetaSaverDao {
	
	@Inject
	private EntityManager entityManager;
	
	@Inject
	private AddProducaoDao addProducaoDao;
	
	/**
	 * Método resposável pelo encio de dados do Coleta
	 * 
	 * @param info
	 * @return
	 * @throws Exception
	 */
	public AddPrograma salvarDadosEnvioColeta(ParametrosExecutorEnvioColeta params, DadosPersistenciaEnvioColeta dados) throws Exception{
		
		try{
			
			Map<ECategoriaPersistenciaColeta, HashMap<Long, AddContexto>> mapaCategoriaIdContextoAddContexto = new HashMap<>();
			mapaCategoriaIdContextoAddContexto.put(ECategoriaPersistenciaColeta.PROJETO, new HashMap<Long, AddContexto>());
			mapaCategoriaIdContextoAddContexto.put(ECategoriaPersistenciaColeta.LINHA_PESQUISA, new HashMap<Long, AddContexto>());
			mapaCategoriaIdContextoAddContexto.put(ECategoriaPersistenciaColeta.AREA_CONCENTRACAO, new HashMap<Long, AddContexto>());
			
			AddPrograma addPrograma = insertProgramaAndSituacaoAtual(dados.getAddPrograma(), params.getFilaProcessamento());
			
			insertAreaConcentracao(addPrograma.getAddContextos(), mapaCategoriaIdContextoAddContexto.get(ECategoriaPersistenciaColeta.AREA_CONCENTRACAO));
			
			Map<Long, AddCurso> mapaIdCursoAddCurso = insertCurso(addPrograma.getAddCursos());
			
			Map<Long, AddProgramaIes> mapaIdIesAddProgramaIes = insertProgramaIes(addPrograma.getAddProgramaInstituicoes());
			
			Map<Long, AddMinterDinter> mapaIdMinterDinterAddMinterDinter = insertMinterDinter(dados.getListaAddMinterDinter(), mapaIdIesAddProgramaIes);
			
			insertProposta(dados.getListaAddPropostaPrograma(), addPrograma);
			
			Map<Long, AddDocente> mapaIdDocenteAddDocente = insertDocente(dados.getListaAddDocente(), mapaIdIesAddProgramaIes,mapaIdMinterDinterAddMinterDinter,null);
			
			Map<Long, AddParticipanteExterno> mapaIdParticipanteAddParticipante = insertParticipanteExterno(dados.getListaAddParticipanteExterno(), mapaIdIesAddProgramaIes);

			Map<Long, AddPosDoc> mapaIdPosDocAddPosDoc = insertPosDoc(dados.getListaAddPosDoc(), mapaIdIesAddProgramaIes);
			
			Map<Long, AddDiscente> mapaIdDiscenteAddDiscente = insertDiscente(dados.getListaAddDiscente(), mapaIdIesAddProgramaIes, mapaIdCursoAddCurso, mapaIdMinterDinterAddMinterDinter);

            Map<Long, AddEgresso> mapaIdEgressoAddEgresso = insertEgresso(dados.getListaAddEgresso(), mapaIdIesAddProgramaIes, mapaIdDiscenteAddDiscente);
			
			Map<Long, AddOrientacao> mapaIdOrientacaoAddOrientacao = insertAddOrientadores(addPrograma, dados.getListaAddOrientacao(), mapaIdDocenteAddDocente, mapaIdParticipanteAddParticipante, mapaIdPosDocAddPosDoc);
			
			insertAddBolsaDiscente(dados.getListaAddBolsaDiscente());
			
			Map<Long, AddFinanciador> mapaIdProgramaFinanciadorAddFinanciador = insertProgramaFinanciador(dados.getListaAddFinanciador(), addPrograma);
			
			insertContexto(dados.getListaAddContexto(), addPrograma, mapaIdDiscenteAddDiscente, mapaIdDocenteAddDocente, mapaIdParticipanteAddParticipante, mapaIdPosDocAddPosDoc, mapaIdEgressoAddEgresso, mapaIdProgramaFinanciadorAddFinanciador, mapaCategoriaIdContextoAddContexto);
			
			Map<Long, AddDisciplina> mapaIdDisciplinaCursoAddDisciplina = insertDisciplina(dados.getListaAddDisciplina(), mapaIdIesAddProgramaIes, mapaIdCursoAddCurso);
			
			insertAddDisciplinaContexto(addPrograma, dados.getListaAddDisciplinaContexto(), mapaCategoriaIdContextoAddContexto.get(ECategoriaPersistenciaColeta.AREA_CONCENTRACAO));
			
			insertDisciplinaTurmaDocente(dados.getListaAddDisciplinaTurmaDocente(), mapaIdIesAddProgramaIes, mapaIdDisciplinaCursoAddDisciplina, mapaIdDiscenteAddDiscente, mapaIdDocenteAddDocente, mapaIdParticipanteAddParticipante, mapaIdPosDocAddPosDoc, mapaIdEgressoAddEgresso, mapaIdMinterDinterAddMinterDinter);
			
			Map<Long, AddProducao> mapaIdProducaoAddProducao = insertProducao(dados.getListaAddProducao(), mapaIdIesAddProgramaIes, mapaCategoriaIdContextoAddContexto, mapaIdDiscenteAddDiscente, mapaIdDocenteAddDocente, mapaIdParticipanteAddParticipante, mapaIdPosDocAddPosDoc, mapaIdEgressoAddEgresso);
			
			Map<Long, AddProducao> mapaTrabalhoConclusao = insertTrabalhoConclusao(dados.getListaAddTrabalhoConclusao(), mapaIdIesAddProgramaIes, mapaCategoriaIdContextoAddContexto, mapaIdDiscenteAddDiscente, mapaIdDocenteAddDocente, mapaIdParticipanteAddParticipante, mapaIdPosDocAddPosDoc, mapaIdProgramaFinanciadorAddFinanciador, mapaIdProducaoAddProducao, mapaIdOrientacaoAddOrientacao,mapaIdEgressoAddEgresso);
			
			insertProducaoRelevante(dados.getListaAddProducaoRelevante(), mapaIdProducaoAddProducao);
			
			insertTrabalhosConclusaoProducaoByProducaoPPGAcademicos(mapaIdProducaoAddProducao.values(), mapaTrabalhoConclusao, mapaIdIesAddProgramaIes);

			getSession().flush();
			
			return addPrograma;

		}finally{
			getSession().clear();
		}
		
	}
	
	/**
	 * Insere o registo de AddPrograma na foto
	 * @param dados
	 * @param fila
	 */
	private AddPrograma insertProgramaAndSituacaoAtual(AddPrograma addPrograma, FilaProcessamento fila) {
		
		save(addPrograma);
		
		AddProgramaSituacao addSituacao = new AddProgramaSituacao();
		
		addSituacao.setTipoSituacao(ETipoSituacaoAddPrograma.ENVIADA.getId());
		addSituacao.setDataSituacao(new Date());
		addSituacao.setObservacao("Envio da solicitação " + fila.getNumeroAno() + " para homologação da pro-reitoria.");
		addSituacao.setAddPrograma(addPrograma);
		
		PapelPessoa papel = fila.getCoordenador().getRelacionamento().getSubPapel();
		addSituacao.setIdPapelPessoa(papel.getId());
		addSituacao.setDsTipoPapel(papel.getTipoPapel().getDescricao());
		addSituacao.setNmPessoa(papel.getPessoa().getNmPessoa());
		
		save(addSituacao);
		
		addPrograma.setSituacaoAtual(addSituacao);
		update(addPrograma);
		
		return addPrograma;
	}
	
	private void insertAreaConcentracao(List<AddContexto> addContextos, HashMap<Long, AddContexto> mapaIdAreaConcentracaoAddContexto) {
		if(ValidatorUtil.isNotEmpty(addContextos)){
			for(AddContexto add : addContextos){
				save(add);
				mapaIdAreaConcentracaoAddContexto.put(add.getIdAreaConcentracao(), add);
			}
		}
	}

	/**
	 * Método responsável pela inserção {@link ProgramaInstituicaoEnsino} no portal coleta
	 * 
	 * @param dados
	 * @param fila
	 * @throws DAOException 
	 * @
	 */
	private Map<Long, AddProgramaIes> insertProgramaIes(List<AddProgramaIes> dados) throws DAOException {
		Map<Long, AddProgramaIes> mapaIdIesAddProgramaIes = new HashMap<>();
		for(AddProgramaIes addProgramaIes : dados){
			save(addProgramaIes);
			mapaIdIesAddProgramaIes.put(addProgramaIes.getIdIes(), addProgramaIes);
		}
		return mapaIdIesAddProgramaIes;
	}
	
	/**
	 * Método responsável pela inserção de um {@link Curso} no portal coleta
	 *  
	 * @param dados
	 * @
	 */
	private Map<Long, AddCurso> insertCurso(List<AddCurso> dados) {
		Map<Long, AddCurso> mapaIdCursoAddCurso = new HashMap<>();
		if(ValidatorUtil.isNotEmpty(dados)){
			for(AddCurso addCurso : dados){
				save(addCurso);
				insertCursoAreaConcentracao(addCurso.getAddContextos());
				mapaIdCursoAddCurso.put(addCurso.getIdCurso(), addCurso);
			}
		}
		return mapaIdCursoAddCurso;
	}
	
	private void insertCursoAreaConcentracao(List<AddContexto> addContextos) {
		if(ValidatorUtil.isNotEmpty(addContextos)){
			for(AddContexto add : addContextos){
				save(add);
			}
		}
	}

	/**
	 * Método responsável pela inserção de {@link PropostaPrograma} no portal coleta
	 * 
	 * @param dados
	 * @
	 */
	private void insertProposta(List<AddPropostaPrograma> dados, AddPrograma addPrograma) {
		if(ValidatorUtil.isNotEmpty(dados)){
			for(AddPropostaPrograma addProposta : dados){
				addProposta.setAddPrograma(addPrograma);
				save(addProposta);
			}
		}
	}
	
	/**
	 * Método responsável pela inserção de {@link Docente} no portal coleta
	 * 
	 * @param dados
	 * @
	 */
	private Map<Long, AddDocente> insertDocente(List<AddDocente> dados, Map<Long, AddProgramaIes> mapaIdIesAddProgramaIes, Map<Long, AddMinterDinter> mapaIdMinterDinterAddMinterDinter,Map<Long, AddDocenteAfastamento> mapaIdDocenteAfastamento) {
		Map<Long, AddDocente> mapaIdDocenteAddDocente = new HashMap<>();
		if(ValidatorUtil.isNotEmpty(dados)){
			for(AddDocente addDocente : dados){
				
				AddProgramaIes addProgramaIes = mapaIdIesAddProgramaIes.get(addDocente.getAddProgramaIes().getIdIes());
				addDocente.setAddProgramaIes(addProgramaIes);
				addDocente.setAddPrograma(addProgramaIes.getAddPrograma());
				save(addDocente);
				
				if(ValidatorUtil.isNotEmpty(addDocente.getCategorias())){
					insertAddCategoriaDocente(addDocente.getCategorias());
				}

				if(ValidatorUtil.isNotEmpty(addDocente.getAddDocenteMinterDinters())) {
				    for(AddDocenteMinterDinter addDocenteMinterDinter : addDocente.getAddDocenteMinterDinters()) {
				        if(mapaIdMinterDinterAddMinterDinter.containsKey(addDocenteMinterDinter.getAddMinterDinter().getIdMinterDinter())) {
                            addDocenteMinterDinter.setAddMinterDinter(mapaIdMinterDinterAddMinterDinter.get(addDocenteMinterDinter.getAddMinterDinter().getIdMinterDinter()));
                            addDocenteMinterDinter.setAddDocente(addDocente);
                            addDocenteMinterDinter.setAddPrograma(addDocente.getAddPrograma());
                            save(addDocenteMinterDinter);
				        }
                    }
                }
				
				//09/11/22 - Salvar nova lista de afastamentos.
				if(ValidatorUtil.isNotEmpty(addDocente.getAddDocenteAfastamentos())) {
				    for(AddDocenteAfastamento addDocenteAfastamento : addDocente.getAddDocenteAfastamentos()) {
				    		addDocenteAfastamento.setAddDocente(addDocente);
                            save(addDocenteAfastamento);
                    }
                }
				
				
				
				mapaIdDocenteAddDocente.put(addDocente.getIdDocente(), addDocente);
			}
		}
		return mapaIdDocenteAddDocente;
	}
	
	private void insertAddCategoriaDocente(List<AddCategoriaDocente> dados){
		if(ValidatorUtil.isNotEmpty(dados)){
			for(AddCategoriaDocente addCat : dados) {
				save(addCat);
			}
		}
	}
	
	private Map<Long, AddDocenteAfastamento> insertAddAfastamentos(List<AddDocenteAfastamento> dados){
		Map<Long, AddDocenteAfastamento> mapaIdDocenteAfastamento =  new HashMap<>();
		if(ValidatorUtil.isNotEmpty(dados)){
			for(AddDocenteAfastamento addAfastamento : dados) {
				save(addAfastamento);
				mapaIdDocenteAfastamento.put(addAfastamento.getId(), addAfastamento);
				
			}
			
		}
		return mapaIdDocenteAfastamento;
	}
	
	/**
	 * Método responsável pela inserção de {@link Discente} noo portal coleta
	 *    
	 * @param dados
	 * @
	 */
	private Map<Long, AddDiscente> insertDiscente(	List<AddDiscente> dados,
									Map<Long, AddProgramaIes> mapaIdIesAddProgramaIes, 
									Map<Long, AddCurso> mapaIdCursoAddCurso, 
									Map<Long, AddMinterDinter> mapaIdMinterDinterAddMinterDinter) {
		
		Map<Long, AddDiscente> mapaIdDiscenteAddDiscente = new HashMap<>();
		
		if(ValidatorUtil.isNotEmpty(dados)){
			for(AddDiscente addDiscente : dados){
				
				AddProgramaIes addProgramaIes = mapaIdIesAddProgramaIes.get(addDiscente.getAddProgramaIes().getIdIes());
				addDiscente.setAddPrograma(addProgramaIes.getAddPrograma());
				addDiscente.setAddProgramaIes(addProgramaIes);
				
				addDiscente.setAddCurso(null);
				if(addDiscente.getIdCurso() > 0){
					addDiscente.setAddCurso(mapaIdCursoAddCurso.get(addDiscente.getIdCurso()));
				}
				
				addDiscente.setAddMinterDinter(null);
				if(addDiscente.getIdMinterDinter() > 0){
					if(mapaIdMinterDinterAddMinterDinter.containsKey(addDiscente.getIdMinterDinter())){
						addDiscente.setAddMinterDinter(mapaIdMinterDinterAddMinterDinter.get(addDiscente.getIdMinterDinter()));
					}
				}
				
				save(addDiscente);
				//13/07/23 - Salvar nova lista de afastamentos.
				if(ValidatorUtil.isNotEmpty(addDiscente.getAddDiscenteAfastamentos())) {
				    for(AddDiscenteAfastamento addDiscenteAfastamento : addDiscente.getAddDiscenteAfastamentos()) {				    	
                            save(addDiscenteAfastamento);
                    }
                }
				mapaIdDiscenteAddDiscente.put(addDiscente.getIdDiscente(), addDiscente);
			}
		}
		
		return mapaIdDiscenteAddDiscente;
	}
	
	private void insertAddBolsaDiscente(Collection<AddBolsaDiscente> bolsas) {
		if(ValidatorUtil.isNotEmpty(bolsas)) {
			for(AddBolsaDiscente bolsa : bolsas) {
				save(bolsa);
			}
		}
	}

	/**
	 * Método responsável por adicionar {@link Orientacao} no portal coleta
	 * 
	 * @param dados
	 * @
	 */
	private Map<Long, AddOrientacao> insertAddOrientadores(AddPrograma addPrograma, Collection<AddOrientacao> dados, Map<Long, AddDocente> mapaIdDocenteAddDocente,
														   Map<Long, AddParticipanteExterno> mapaIdParticipanteAddParticipante, Map<Long, AddPosDoc> mapaIdPosDocAddPosDoc) {
		Map<Long, AddOrientacao> mapaIdOrientacaoAddOrientacao = new HashMap<>();
		if(!ValidatorUtil.isEmpty(dados)){
			for(AddOrientacao addOrientador : dados){
				
				if(!mapaIdDocenteAddDocente.containsKey(addOrientador.getIdDocente()) && !mapaIdParticipanteAddParticipante.containsKey(addOrientador.getIdParticipante()) && !mapaIdPosDocAddPosDoc.containsKey(addOrientador.getIdPosDoc()))
					continue;
				
				if(addOrientador.getIdDocente() > 0){
					addOrientador.setAddDocente(mapaIdDocenteAddDocente.get(addOrientador.getIdDocente()));
				}else if(addOrientador.getIdParticipante() > 0){
					addOrientador.setAddParticipante(mapaIdParticipanteAddParticipante.get(addOrientador.getIdParticipante()));
				} else if (addOrientador.getIdPosDoc() > 0)
					addOrientador.setAddPosDoc(mapaIdPosDocAddPosDoc.get(addOrientador.getIdPosDoc()));
				
				addOrientador.setAddPrograma(addPrograma);
				
				save(addOrientador);
				
				mapaIdOrientacaoAddOrientacao.put(addOrientador.getIdOrientacao(), addOrientador);
			}
		}
		return mapaIdOrientacaoAddOrientacao;
	}
	
	/**
	 * Método responsável pela inserção de {@link ParticipanteProgramaIes} no portal coleta
	 * 
	 * @param dados
	 * @
	 */
	private Map<Long, AddParticipanteExterno> insertParticipanteExterno(List<AddParticipanteExterno> dados, Map<Long, AddProgramaIes> mapaIdIesAddProgramaIes) {
		Map<Long, AddParticipanteExterno> mapaIdParticipanteAddParticipante = new HashMap<>();
		if(ValidatorUtil.isNotEmpty(dados)){
			for(AddParticipanteExterno addParticipante : dados){
				
				AddProgramaIes addProgramaIes = mapaIdIesAddProgramaIes.get(addParticipante.getAddProgramaIes().getIdIes());
				addParticipante.setAddProgramaIes(addProgramaIes);
				addParticipante.setAddPrograma(addProgramaIes.getAddPrograma());
				save(addParticipante);
				
				for(AddTipoParticipacao addTipo : addParticipante.getTiposParticipacao()){
					save(addTipo);
				}
				
				mapaIdParticipanteAddParticipante.put(addParticipante.getIdParticipanteProgramaIes(), addParticipante);
			}
		}
		return mapaIdParticipanteAddParticipante;
	}

	private Map<Long, AddPosDoc> insertPosDoc(List<AddPosDoc> dados, Map<Long, AddProgramaIes> mapaIdIesAddProgramaIes) {
		Map<Long, AddPosDoc> mapaIdPosDocAddPosDoc = new HashMap<>();

		if (ValidatorUtil.isNotEmpty(dados)) {
			for (AddPosDoc addPosDoc : dados) {
				AddProgramaIes addProgramaIes = mapaIdIesAddProgramaIes.get(addPosDoc.getAddProgramaIes().getIdIes());
				addPosDoc.setAddProgramaIes(addProgramaIes);
				addPosDoc.setAddPrograma(addProgramaIes.getAddPrograma());
				save(addPosDoc);

				mapaIdPosDocAddPosDoc.put(addPosDoc.getIdPosDoc(), addPosDoc);
			}
		}

		return mapaIdPosDocAddPosDoc;
	}



    private Map<Long, AddEgresso> insertEgresso(List<AddEgresso> dados, Map<Long, AddProgramaIes> mapaIdIesAddProgramaIes, Map<Long, AddDiscente> mapaIdDiscenteAddDiscente) {
        Map<Long, AddEgresso> mapaIdEgressoAddEgresso = new HashMap<>();

        if (ValidatorUtil.isNotEmpty(dados)) {
            for (AddEgresso addEgresso : dados) {
                AddProgramaIes addProgramaIes = mapaIdIesAddProgramaIes.get(addEgresso.getAddProgramaIes().getIdIes());
                addEgresso.setAddProgramaIes(addProgramaIes);
                addEgresso.setAddPrograma(addProgramaIes.getAddPrograma());
                save(addEgresso);

                mapaIdEgressoAddEgresso.put(addEgresso.getIdEgresso(), addEgresso);
            }
        }

        return mapaIdEgressoAddEgresso;
    }

	
	/**
	 * Método responsável pela inserção de {@link Financiador} no portal coleta
	 * 
	 * @param dados
	 * @
	 */
	private Map<Long, AddFinanciador> insertProgramaFinanciador(List<AddFinanciador> dados, AddPrograma addPrograma) {
		Map<Long, AddFinanciador> mapaIdProgramaFinanciadorAddFinanciador = new HashMap<>();
		if(!ValidatorUtil.isEmpty(dados)){
			for(AddFinanciador addFinanciador : dados){
				addFinanciador.setAddPrograma(addPrograma);
				save(addFinanciador);
				mapaIdProgramaFinanciadorAddFinanciador.put(addFinanciador.getIdProgramaFinanciador(), addFinanciador);
			}
		}
		return mapaIdProgramaFinanciadorAddFinanciador;
	}
	
	/**
	 * Método responsável pela inserção de {@link ContextoAvaliacao} no portal coleta
	 * 
	 * @param dados
	 * @param mapaIdProgramaFinanciadorAddFinanciador 
	 * @
	 */
	private void insertContexto(List<AddContexto> dados, 
								AddPrograma addPrograma, 
								Map<Long, AddDiscente> mapaIdDiscenteAddDiscente, 
								Map<Long, AddDocente> mapaIdDocenteAddDocente, 
								Map<Long, AddParticipanteExterno> mapaIdParticipanteAddParticipante,
								Map<Long, AddPosDoc> mapaIdPosDocAddPosDoc,
                                Map<Long, AddEgresso> mapaIdEgressoAddEgresso,
								Map<Long, AddFinanciador> mapaIdProgramaFinanciadorAddFinanciador, 
								Map<ECategoriaPersistenciaColeta, HashMap<Long, AddContexto>> mapaCategoriaIdContextoAddContexto) {
		
		if(ValidatorUtil.isNotEmpty(dados)){
			for(AddContexto addContexto : dados){

				addContexto.setAddPrograma(addPrograma);
				save(addContexto);
				
				if(ValidatorUtil.isNotEmpty(addContexto.getAddMembros())){
					insertMembroProjeto(addContexto.getAddMembros(), addPrograma, mapaIdDiscenteAddDiscente, mapaIdDocenteAddDocente, mapaIdParticipanteAddParticipante, mapaIdPosDocAddPosDoc, mapaIdEgressoAddEgresso);
				}
				if(ValidatorUtil.isNotEmpty(addContexto.getAddFinanciadores())){
					insertFinanciadorProjeto(addContexto.getAddFinanciadores(), addPrograma, mapaIdProgramaFinanciadorAddFinanciador);
				}
				
				if(ValidatorUtil.isNotEmpty(addContexto.getIdProjeto())){
					mapaCategoriaIdContextoAddContexto.get(ECategoriaPersistenciaColeta.PROJETO).put(addContexto.getIdProjeto(), addContexto);
				}else if(ValidatorUtil.isNotEmpty(addContexto.getIdLinhaPesquisa())){
					mapaCategoriaIdContextoAddContexto.get(ECategoriaPersistenciaColeta.LINHA_PESQUISA).put(addContexto.getIdLinhaPesquisa(), addContexto);
				}else if(ValidatorUtil.isNotEmpty(addContexto.getIdAreaConcentracao())){
					mapaCategoriaIdContextoAddContexto.get(ECategoriaPersistenciaColeta.AREA_CONCENTRACAO).put(addContexto.getIdAreaConcentracao(), addContexto);
				}
			}
		}
		
	}
	
	/**
	 * Método responsável pela inserção do {@link MembroProjeto} no portal coleta
	 * 
	 * @param dados
	 * @
	 */
	private void insertMembroProjeto(List<AddMembroProjeto> dados, AddPrograma addPrograma, Map<Long, AddDiscente> mapaIdDiscenteAddDiscente, Map<Long, AddDocente> mapaIdDocenteAddDocente,
									 Map<Long, AddParticipanteExterno> mapaIdParticipanteAddParticipante, Map<Long, AddPosDoc> mapaIdPosDocAddPosDoc, Map<Long, AddEgresso> mapaIdEgressoAddEgresso) {
		if(ValidatorUtil.isNotEmpty(dados)){
			for(AddMembroProjeto addMembro : dados){
				
				addMembro.setAddPrograma(addPrograma);
				
				if(addMembro.getIdDiscente() > 0){
					addMembro.setAddDiscente(mapaIdDiscenteAddDiscente.get(addMembro.getIdDiscente()));
				}else if(addMembro.getIdDocente() > 0){
					addMembro.setAddDocente(mapaIdDocenteAddDocente.get(addMembro.getIdDocente()));
				}else if(addMembro.getIdParticipante() > 0){
					addMembro.setAddParticipante(mapaIdParticipanteAddParticipante.get(addMembro.getIdParticipante()));
				} else if (addMembro.getIdPosDoc() > 0)
					addMembro.setAddPosDoc(mapaIdPosDocAddPosDoc.get(addMembro.getIdPosDoc()));
                else if (addMembro.getIdEgresso() > 0)
                    addMembro.setAddEgresso(mapaIdEgressoAddEgresso.get(addMembro.getIdEgresso()));
				
				if(ValidatorUtil.isNotEmpty(addMembro.getAddDiscente()) || ValidatorUtil.isNotEmpty(addMembro.getAddDocente()) ||
                        ValidatorUtil.isNotEmpty(addMembro.getAddParticipante()) || ValidatorUtil.isNotEmpty(addMembro.getAddPosDoc())
                        || ValidatorUtil.isNotEmpty(addMembro.getAddEgresso())){
					save(addMembro);
				}
			}
		}
	}
	
	/**
	 * Método responsável pela inserção do {@link FinanciadorProjeto} no portal coleta
	 *  
	 * @param dados
	 * @
	 */
	private void insertFinanciadorProjeto(List<AddFinanciadorProjeto> dados, AddPrograma addPrograma, Map<Long, AddFinanciador> mapaIdProgramaFinanciadorAddFinanciador) {
		if(ValidatorUtil.isNotEmpty(dados)){
			for(AddFinanciadorProjeto addFinanciadorProjeto : dados){
				//É necessário ter o addFinanciador
				if(mapaIdProgramaFinanciadorAddFinanciador.containsKey(addFinanciadorProjeto.getIdProgramaFinanciador())){
					addFinanciadorProjeto.setAddPrograma(addPrograma);
					addFinanciadorProjeto.setAddFinanciador(mapaIdProgramaFinanciadorAddFinanciador.get(addFinanciadorProjeto.getIdProgramaFinanciador()));
					save(addFinanciadorProjeto);
				}
			}
		}
	}
	
	/**
	 * Método responsável pela inserção do {@link PropostaMinterDinter} no portal coleta
	 * 
	 * @param dados
	 * @
	 */
	private Map<Long, AddMinterDinter> insertMinterDinter(List<AddMinterDinter> dados, Map<Long, AddProgramaIes> mapaIdIesAddProgramaIes) {
		Map<Long, AddMinterDinter> mapaIdMinterDinterAddMinterDinter =  new HashMap<>();
		if(!ValidatorUtil.isEmpty(dados)){
			for(AddMinterDinter addMinterDinter : dados){
				
				AddProgramaIes addProgramaIes = mapaIdIesAddProgramaIes.get(addMinterDinter.getAddProgramaIes().getIdIes());
				addMinterDinter.setAddPrograma(addProgramaIes.getAddPrograma());
				addMinterDinter.setAddProgramaIes(addProgramaIes);
				save(addMinterDinter);

				for(AddMinterDinterInstituicao ies : addMinterDinter.getInstituicoes()) {
				    ies.setAddMinterDinter(addMinterDinter);
				    save(ies);
                }
				
				mapaIdMinterDinterAddMinterDinter.put(addMinterDinter.getIdMinterDinter(), addMinterDinter);
			}
		}
		return mapaIdMinterDinterAddMinterDinter;
	}
	
	/**
	 * Método responsável pela inserção de {@link Disciplina} no portal coleta
	 * 
	 * @param dados
	 * @
	 */
	private Map<Long, AddDisciplina> insertDisciplina(List<AddDisciplina> dados, Map<Long, AddProgramaIes> mapaIdIesAddProgramaIes, Map<Long, AddCurso> mapaIdCursoAddCurso) {
		Map<Long, AddDisciplina> mapaIdDisciplinaCursoAddDisciplina = new HashMap<>();
		if(!ValidatorUtil.isEmpty(dados)){
			for(AddDisciplina addDisciplina : dados){
				
				AddProgramaIes addProgramaIes = mapaIdIesAddProgramaIes.get(addDisciplina.getAddProgramaIes().getIdIes());
				addDisciplina.setAddProgramaIes(addProgramaIes);
				addDisciplina.setAddPrograma(addProgramaIes.getAddPrograma());
				addDisciplina.setAddCurso(mapaIdCursoAddCurso.get(addDisciplina.getIdCurso()));
				save(addDisciplina);
				
				mapaIdDisciplinaCursoAddDisciplina.put(addDisciplina.getIdDisciplinaCurso(), addDisciplina);
			}
		}
		return mapaIdDisciplinaCursoAddDisciplina;
	}
	
	public void insertAddDisciplinaContexto(AddPrograma addPrograma, List<AddDisciplinaContexto> listaAddDisciplinaContexto, Map<Long, AddContexto> mapaIdAreaAddContexto){
		if(ValidatorUtil.isNotEmpty(listaAddDisciplinaContexto)){
			for(AddDisciplinaContexto addDisciplinaContexto : listaAddDisciplinaContexto){
				addDisciplinaContexto.setAddContexto(mapaIdAreaAddContexto.get(addDisciplinaContexto.getIdAreaConcentracao()));
				addDisciplinaContexto.setAddPrograma(addPrograma);
				save(addDisciplinaContexto);
			}
		}
	}
	
	/**
	 * Método responsável pela inserção de {@link Disciplina} associada ao {@link DocenteTurma} 
	 * no portal coleta
	 * 
	 * @param dados
	 * @
	 */
	private void insertDisciplinaTurmaDocente(	List<AddDisciplinaTurmaDocente> dados, 
												Map<Long, AddProgramaIes> mapaIdIesAddProgramaIes, 
												Map<Long, AddDisciplina> mapaIdDisciplinaCursoAddDisciplina,
												Map<Long, AddDiscente> mapaIdDiscenteAddDiscente, 
												Map<Long, AddDocente> mapaIdDocenteAddDocente, 
												Map<Long, AddParticipanteExterno> mapaIdParticipanteAddParticipante,
												Map<Long, AddPosDoc> mapaIdPosDocAddPosDoc,
                                                Map<Long, AddEgresso> mapaIdEgressoAddEgresso,
												Map<Long, AddMinterDinter> mapaIdMinterDinterAddMinterDinter) {
		if(!ValidatorUtil.isEmpty(dados)){
			for(AddDisciplinaTurmaDocente addDisciplinaTurmaDocente : dados){

				AddProgramaIes addProgramaIes = mapaIdIesAddProgramaIes.get(addDisciplinaTurmaDocente.getAddProgramaIes().getIdIes());
				addDisciplinaTurmaDocente.setAddPrograma(addProgramaIes.getAddPrograma());
				addDisciplinaTurmaDocente.setAddProgramaIes(addProgramaIes);
				addDisciplinaTurmaDocente.setAddMinterDinter(mapaIdMinterDinterAddMinterDinter.get(addDisciplinaTurmaDocente.getIdMinterDinter()));
				
				if(addDisciplinaTurmaDocente.getIdDocente() > 0){
					if(!mapaIdDocenteAddDocente.containsKey(addDisciplinaTurmaDocente.getIdDocente()))
						continue;
					addDisciplinaTurmaDocente.setAddDocente(mapaIdDocenteAddDocente.get(addDisciplinaTurmaDocente.getIdDocente()));
				
				}else if(addDisciplinaTurmaDocente.getIdDiscente() > 0){
					if(!mapaIdDiscenteAddDiscente.containsKey(addDisciplinaTurmaDocente.getIdDiscente()))
						continue;
					addDisciplinaTurmaDocente.setAddDiscente(mapaIdDiscenteAddDiscente.get(addDisciplinaTurmaDocente.getIdDiscente()));
				
				}else if(addDisciplinaTurmaDocente.getIdParticipante() > 0){
					if(!mapaIdParticipanteAddParticipante.containsKey(addDisciplinaTurmaDocente.getIdParticipante()))
						continue;
					addDisciplinaTurmaDocente.setAddParticipanteExterno(mapaIdParticipanteAddParticipante.get(addDisciplinaTurmaDocente.getIdParticipante()));
				} else if (addDisciplinaTurmaDocente.getIdPosDoc() > 0) {
					if (!mapaIdPosDocAddPosDoc.containsKey(addDisciplinaTurmaDocente.getIdPosDoc()))
						continue;
					addDisciplinaTurmaDocente.setAddPosDoc(mapaIdPosDocAddPosDoc.get(addDisciplinaTurmaDocente.getIdPosDoc()));
				}  else if (addDisciplinaTurmaDocente.getIdEgresso() > 0) {
                    if (!mapaIdEgressoAddEgresso.containsKey(addDisciplinaTurmaDocente.getIdEgresso()))
                        continue;
                    addDisciplinaTurmaDocente.setAddEgresso(mapaIdEgressoAddEgresso.get(addDisciplinaTurmaDocente.getIdEgresso()));
                }
				
				//Se não tem a disciplinaCurso então passa reto
				if(!mapaIdDisciplinaCursoAddDisciplina.containsKey(addDisciplinaTurmaDocente.getIdDisciplinaCurso())){
					continue;
				}
				
				addDisciplinaTurmaDocente.setAddDisciplina(mapaIdDisciplinaCursoAddDisciplina.get(addDisciplinaTurmaDocente.getIdDisciplinaCurso()));
				
				save(addDisciplinaTurmaDocente);
			}
		}
	}
	
	/**
	 * Método responsável pela inserção de {@link Producao} no portal coleta
	 * 
	 * @param dados
	 * @
	 */
	private Map<Long, AddProducao> insertProducao(List<AddProducao> dados, 
								Map<Long, AddProgramaIes> mapaIdIesAddProgramaIes, 
								Map<ECategoriaPersistenciaColeta, HashMap<Long, AddContexto>> mapaCategoriaIdContextoAddContexto, 
								Map<Long, AddDiscente> mapaIdDiscenteAddDiscente, 
								Map<Long, AddDocente> mapaIdDocenteAddDocente, 
								Map<Long, AddParticipanteExterno> mapaIdParticipanteAddParticipante,
							  	Map<Long, AddPosDoc> mapaIdPosDocAddPosDoc, Map<Long, AddEgresso> mapaIdEgressoAddEgresso) {
		
		Map<Long, AddProducao> mapaIdProducaoAddProducao = new HashMap<>();
		
		if(!ValidatorUtil.isEmpty(dados)){
			for(AddProducao addProducao : dados){
				
				AddProgramaIes addProgramaIes = mapaIdIesAddProgramaIes.get(addProducao.getAddProgramaIes().getIdIes());
				addProducao.setAddProgramaIes(addProgramaIes);
				addProducao.setAddPrograma(addProgramaIes.getAddPrograma());
				
				if(addProducao.getIdProjetoPesquisa() > 0){
					addProducao.setAddContexto(mapaCategoriaIdContextoAddContexto.get(ECategoriaPersistenciaColeta.PROJETO).get(addProducao.getIdProjetoPesquisa()));
				}else if(addProducao.getIdLinhaPesquisa() > 0){
					addProducao.setAddContexto(mapaCategoriaIdContextoAddContexto.get(ECategoriaPersistenciaColeta.LINHA_PESQUISA).get(addProducao.getIdLinhaPesquisa()));
				}else if(addProducao.getIdAreaConcentracao() > 0){
					addProducao.setAddContexto(mapaCategoriaIdContextoAddContexto.get(ECategoriaPersistenciaColeta.AREA_CONCENTRACAO).get(addProducao.getIdAreaConcentracao()));
				}
				
				save(addProducao);
				
				insertAutorProducao(addProgramaIes.getAddPrograma(), addProducao.getAutores(), mapaIdDiscenteAddDiscente, mapaIdDocenteAddDocente, mapaIdParticipanteAddParticipante, mapaIdPosDocAddPosDoc,mapaIdEgressoAddEgresso);
				insertDetalheProducao(addProducao.getDetalhes());
				
				mapaIdProducaoAddProducao.put(addProducao.getIdProducao(), addProducao);
			}
		}
		
		return mapaIdProducaoAddProducao;
	}
	
	private Map<Long, AddProducao> insertTrabalhoConclusao(List<AddProducao> dados,
			Map<Long, AddProgramaIes> mapaIdIesAddProgramaIes,
			Map<ECategoriaPersistenciaColeta, HashMap<Long, AddContexto>> mapaCategoriaIdContextoAddContexto,
			Map<Long, AddDiscente> mapaIdDiscenteAddDiscente, Map<Long, AddDocente> mapaIdDocenteAddDocente,
			Map<Long, AddParticipanteExterno> mapaIdParticipanteAddParticipante,
		 	Map<Long, AddPosDoc> mapaIdPosDocAddPosDoc,
			Map<Long, AddFinanciador> mapaIdProgramaFinanciadorAddFinanciador,
			Map<Long, AddProducao> mapaIdProducaoAddProducao,
			Map<Long, AddOrientacao> mapaIdOrientacaoAddOrientacao, Map<Long, AddEgresso> mapaIdEgressoAddEgresso) {

		Map<Long, AddProducao> mapaIdTccAddProducao = new HashMap<Long, AddProducao>();
		
		if(ValidatorUtil.isNotEmpty(dados)){
			for(AddProducao addProducao : dados){
				
				AddProgramaIes addProgramaIes = mapaIdIesAddProgramaIes.get(addProducao.getAddProgramaIes().getIdIes());
				addProducao.setAddProgramaIes(addProgramaIes);
				addProducao.setAddPrograma(addProgramaIes.getAddPrograma());
				
				if(addProducao.getIdProjetoPesquisa() > 0){
					addProducao.setAddContexto(mapaCategoriaIdContextoAddContexto.get(ECategoriaPersistenciaColeta.PROJETO).get(addProducao.getIdProjetoPesquisa()));
				}else if(addProducao.getIdLinhaPesquisa() > 0){
					addProducao.setAddContexto(mapaCategoriaIdContextoAddContexto.get(ECategoriaPersistenciaColeta.LINHA_PESQUISA).get(addProducao.getIdLinhaPesquisa()));
				}else if(addProducao.getIdAreaConcentracao() > 0){
					addProducao.setAddContexto(mapaCategoriaIdContextoAddContexto.get(ECategoriaPersistenciaColeta.AREA_CONCENTRACAO).get(addProducao.getIdAreaConcentracao()));
				}
				
				save(addProducao);
				
				AddOrientacaoTcc addOrientacaoTcc = addProducao.getAddOrientacaoTcc();
				if(addOrientacaoTcc != null){
					if(mapaIdOrientacaoAddOrientacao.containsKey(addOrientacaoTcc.getAddOrientacao().getIdOrientacao())){
						addOrientacaoTcc.setAddPrograma(addProgramaIes.getAddPrograma());
						addOrientacaoTcc.setAddOrientacao(mapaIdOrientacaoAddOrientacao.get(addOrientacaoTcc.getAddOrientacao().getIdOrientacao()));
						save(addOrientacaoTcc);
					}
				}
				
				AddAutorProducao addAutorPrincipal = addProducao.getAddAutorPrincipal();
				if(addAutorPrincipal != null){
					AddDiscente addDiscente = mapaIdDiscenteAddDiscente.get(addAutorPrincipal.getIdDiscente());
					if(addDiscente != null){
						addAutorPrincipal.setAddPrograma(addProgramaIes.getAddPrograma());
						addAutorPrincipal.setAddDiscente(addDiscente);
						save(addAutorPrincipal);
					}
				}
				
				insertBancaProducao(addProgramaIes.getAddPrograma(), addProducao.getBanca(), mapaIdDiscenteAddDiscente, mapaIdDocenteAddDocente, mapaIdParticipanteAddParticipante, mapaIdPosDocAddPosDoc,mapaIdEgressoAddEgresso);
				insertFinanciadorProducao(addProgramaIes.getAddPrograma(), addProducao.getFinanciadores(), mapaIdProgramaFinanciadorAddFinanciador);
				insertTrabalhoConclusaoProducao(addProducao.getProducoesAssociadas(), addProgramaIes.getAddPrograma(), mapaIdProducaoAddProducao);
				
				mapaIdTccAddProducao.put(addProducao.getIdProducao(), addProducao);
			}
		}
		return mapaIdTccAddProducao;
	}
	
	/**
	 * Método responsável pela inserção da associação do trabalho de conclusão com produções intelectuais
	 * @param list
	 * @ 
	 */
	private void insertTrabalhoConclusaoProducao(List<AddTrabalhoProducao> dados, AddPrograma addPrograma, Map<Long, AddProducao> mapaIdProducaoAddProducao)  {
		if(ValidatorUtil.isNotEmpty(dados)){
			for(AddTrabalhoProducao add : dados){
				add.setAddPrograma(addPrograma);
				add.setAddProducao(mapaIdProducaoAddProducao.get(add.getIdProducaoIntelectual()));
				save(add);
			}
		}
	}
	
	/**
	 * Método responsável pela inserção de {@link AutorProducao} no portal coleta
	 * 
	 * @param dados
	 * @
	 */
	private void insertAutorProducao(AddPrograma addPrograma, List<AddAutorProducao> dados, Map<Long, AddDiscente> mapaIdDiscenteAddDiscente, Map<Long, AddDocente> mapaIdDocenteAddDocente,
									 Map<Long, AddParticipanteExterno> mapaIdParticipanteAddParticipante, Map<Long, AddPosDoc> mapaIdPosDocAddPosDoc,Map<Long, AddEgresso> mapaIdEgressoAddEgresso) {
		if(!ValidatorUtil.isEmpty(dados)){
			for(AddAutorProducao addAutorProducao : dados){
				
				if(addAutorProducao.getIdDiscente() > 0){
					addAutorProducao.setAddDiscente(mapaIdDiscenteAddDiscente.get(addAutorProducao.getIdDiscente()));
				}else if(addAutorProducao.getIdDocente() > 0){
					addAutorProducao.setAddDocente(mapaIdDocenteAddDocente.get(addAutorProducao.getIdDocente()));
				}else if(addAutorProducao.getIdParticipante() > 0){
					addAutorProducao.setAddParticipante(mapaIdParticipanteAddParticipante.get(addAutorProducao.getIdParticipante()));
				} else if (addAutorProducao.getIdPosDoc() > 0)
					addAutorProducao.setAddPosDoc(mapaIdPosDocAddPosDoc.get(addAutorProducao.getIdPosDoc()));
                else if (addAutorProducao.getIdEgresso() > 0)
                    addAutorProducao.setAddEgresso(mapaIdEgressoAddEgresso.get(addAutorProducao.getIdEgresso()));



				if( ValidatorUtil.isNotEmpty(addAutorProducao.getAddDiscente()) ||
					ValidatorUtil.isNotEmpty(addAutorProducao.getAddDocente()) ||
					ValidatorUtil.isNotEmpty(addAutorProducao.getAddParticipante()) ||
					ValidatorUtil.isNotEmpty(addAutorProducao.getAddPosDoc()) ||
                    ValidatorUtil.isNotEmpty(addAutorProducao.getAddEgresso()) ||
					(ValidatorUtil.isNotEmpty(addAutorProducao.getNomeAutor()) && ValidatorUtil.isNotEmpty(addAutorProducao.getAbreviatura()))){
					
					addAutorProducao.setAddPrograma(addPrograma);
					save(addAutorProducao);
				}
				
			}
		}
	}
	
	/**
	 * Método responsável pela inserção de {@link BancaExaminadora} associada a {@link Producao}
	 * no portal coleta
	 * 
	 * @param dados
	 * @
	 */
	private void insertBancaProducao(AddPrograma addPrograma, List<AddBancaProducao> dados, Map<Long, AddDiscente> mapaIdDiscenteAddDiscente, Map<Long, AddDocente> mapaIdDocenteAddDocente,
									 Map<Long, AddParticipanteExterno> mapaIdParticipanteAddParticipante, Map<Long, AddPosDoc> mapaIdPosDocAddPosDoc,Map<Long, AddEgresso> mapaIdEgressoAddEgresso) {
		if(!ValidatorUtil.isEmpty(dados)){
			for(AddBancaProducao addBancaProducao : dados){

				if(addBancaProducao.getIdDocente() > 0){
					addBancaProducao.setAddDocente(mapaIdDocenteAddDocente.get(addBancaProducao.getIdDocente()));
				}else if(addBancaProducao.getIdParticipante() > 0){
					addBancaProducao.setAddParticipante(mapaIdParticipanteAddParticipante.get(addBancaProducao.getIdParticipante()));
				}else if(addBancaProducao.getIdDiscente() > 0){
					addBancaProducao.setAddDiscente(mapaIdDiscenteAddDiscente.get(addBancaProducao.getIdDiscente()));
				} else if (addBancaProducao.getIdPosDoc() > 0)
					addBancaProducao.setAddPosDoc(mapaIdPosDocAddPosDoc.get(addBancaProducao.getIdPosDoc()));
                else if (addBancaProducao.getIdEgresso() > 0)
                    addBancaProducao.setAddEgresso(mapaIdEgressoAddEgresso.get(addBancaProducao.getIdEgresso()));
				
				if(ValidatorUtil.isNotEmpty(addBancaProducao.getAddDocente()) || ValidatorUtil.isNotEmpty(addBancaProducao.getAddDiscente())
                        || ValidatorUtil.isNotEmpty(addBancaProducao.getAddParticipante())
						|| ValidatorUtil.isNotEmpty(addBancaProducao.getAddPosDoc())
                        || ValidatorUtil.isNotEmpty(addBancaProducao.getAddEgresso())
                ){
					addBancaProducao.setAddPrograma(addPrograma);
					save(addBancaProducao);
				}
			}
		}
	}
	
	/**
	 * Método responsável pela inserção de {@link Financiador} associado a {@link Producao} 
	 * no portal coleta
	 * 
	 * @param dados
	 * @
	 */
	private void insertFinanciadorProducao(AddPrograma addPrograma, List<AddFinanciadorProducao> dados, Map<Long, AddFinanciador> mapaIdProgramaFinanciadorAddFinanciador) {
		if(!ValidatorUtil.isEmpty(dados)){
			for(AddFinanciadorProducao addFinanciadorProducao : dados){
				AddFinanciador addFinanciador = mapaIdProgramaFinanciadorAddFinanciador.get(addFinanciadorProducao.getIdProgramaFinanciador());
				if(addFinanciador != null){
					addFinanciadorProducao.setAddFinanciador(addFinanciador);
					addFinanciadorProducao.setAddPrograma(addPrograma);
					save(addFinanciadorProducao);
				}
			}
		}
	}
	
	/**
	 * Método responsável pela inserção de detalhe de {@link Producao} no portal coleta
	 * 
	 * @param dados
	 * @
	 */
	private void insertDetalheProducao(List<AddDetalheProducao> dados) {
		if(ValidatorUtil.isNotEmpty(dados)){
			for(AddDetalheProducao addDetalheProducao : dados){
				save(addDetalheProducao);
			}
		}
	}
	
	/**
	 * Método responsável pela inserção de {@link ProducaoRelevante} no portal coleta
	 * 
	 * @param dados
	 * @
	 */
	private void insertProducaoRelevante(List<AddProducaoRelevante> dados, Map<Long, AddProducao> mapaIdProducaoAddProducao) {
		if(ValidatorUtil.isNotEmpty(dados)){
			for(AddProducaoRelevante addProducaoRelevante : dados){
				AddProducao addProducao = mapaIdProducaoAddProducao.get(addProducaoRelevante.getIdProducaoIntelectual());
				addProducaoRelevante.setAddPrograma(addProducao.getAddPrograma());
				addProducaoRelevante.setAddProducao(addProducao);
				save(addProducaoRelevante);
			}
		}
	}
	
	private void insertTrabalhosConclusaoProducaoByProducaoPPGAcademicos(Collection<AddProducao> producoes, Map<Long, AddProducao> mapaTrabalhoConclusao, Map<Long, AddProgramaIes> mapaIdIesAddProgramaIes) {
		for(AddProducao producao : producoes) {
			if(ValidatorUtil.isNotEmpty(producao.getProducoesAssociadas())) {
				AddProgramaIes addProgramaIes = mapaIdIesAddProgramaIes.get(producao.getAddProgramaIes().getIdIes());
				
				for(AddTrabalhoProducao add : producao.getProducoesAssociadas()) {
					AddProducao addTrabalhoConclusao = null;
					add.setAddPrograma(addProgramaIes.getAddPrograma());
					add.setAddTrabalhoConclusao(mapaTrabalhoConclusao.get(add.getIdTrabalhoConclusao()));
					if(ValidatorUtil.isEmpty(add.getAddTrabalhoConclusao())) {
						addTrabalhoConclusao =  addProducaoDao.findAddTrabalhoConlusaoById(add.getIdTrabalhoConclusao());
						add.setAddTrabalhoConclusao(addTrabalhoConclusao);
					}
					
					if(ValidatorUtil.isNotEmpty(addTrabalhoConclusao))
						save(add);
					
				}
			}
		}
	}
	

	private Session getSession(){
		return (Session)entityManager.getDelegate();
	}
	
	private void save(PersistDBLog obj)  {
		setaInfoUsuario(obj);
		getSession().persist(obj);
	}
	
	private void update(PersistDBLog obj)  {
		setaInfoUsuario(obj);
		getSession().update(obj);
	}
	
	private void setaInfoUsuario(PersistDBLog obj) {
		obj.setDsUsuarioUltimaAlteracao("EXECUTOR_COLETA_DADOS");
		obj.setDhUltimaAlteracao(new Date());
	}
	
}
