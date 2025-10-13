package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoLinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.FinanciadorProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProjeto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMembroProjeto;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DiscenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DocenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ParticipanteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.PosDocColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProjetoPesquisaColetaDao;

/**
 * Handler responsável por extrair as informações dos Projetos de Pesquisa para enviar o coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosProjetoPesquisa extends AbstractExecutorColetaDados {

	@Inject
	private ProjetoPesquisaColetaDao projetoDao;
	
	@Inject
	private DiscenteColetaDao discenteColetaDao;
	
	@Inject
	private DocenteColetaDao docenteColetaDao;
	
	@Inject
	private ParticipanteColetaDao participanteColetaDao;
	
	@Inject
	private ProjetoLinhaPesquisaDao projetoLinhaPesquisaDao;

	@Inject
	private PosDocColetaDao posDocColetaDao;
	
	@Override
	public void executarColetaDados() throws Exception {
		
		List<ProjetoPesquisa> projetos = projetoDao.findByPrograma(getIdPrograma(), getAnoBaseCalendario(), false);

		List<ProjetoPesquisa> projetosAssociadosProducao = projetoDao.findProjetosAssociadosProducaoByPrograma(getIdPrograma(), getAnoBaseCalendario());

		List<ProjetoPesquisa> somenteAssociados = new ArrayList<ProjetoPesquisa>();

		if(ValidatorUtil.isNotEmpty(projetos)  && ValidatorUtil.isNotEmpty(projetosAssociadosProducao)) {
            for( ProjetoPesquisa proj : projetosAssociadosProducao ) {
                if( ! projetos.contains(proj) ) {
                    somenteAssociados.add(proj);
                }
            }
        }

        List<ProjetoPesquisa> todosParaSalvar = new ArrayList<ProjetoPesquisa>();
		for(ProjetoPesquisa p : projetos) {
		    todosParaSalvar.add(p);
        }

        if(ValidatorUtil.isNotEmpty(somenteAssociados)) {
            todosParaSalvar.addAll(somenteAssociados);
        }
		
		if(isNotEmpty(todosParaSalvar)){
			
			InformacoesContextoEnvioColeta info = preencherInfo(projetos);

			if (isNotEmpty(somenteAssociados))
            	info = preencherInfoProjetoAssociadoProducao(somenteAssociados,info);
			
			HashMap<ProjetoPesquisa, ProjetoLinhaPesquisa> mapaProjetoLinhaAno = projetoLinhaPesquisaDao.findByProjetoPesquisaAno(SucupiraUtil.getIdsObjetos(projetos), getAnoBaseCalendario());
			
			HashMap<ProjetoPesquisa, ProjetoLinhaPesquisa> mapaProjetoLinhaPesquisa = new HashMap<ProjetoPesquisa, ProjetoLinhaPesquisa>();
			mapaProjetoLinhaPesquisa.putAll(mapaProjetoLinhaAno);
			
			if (isNotEmpty(somenteAssociados)) {
				HashMap<ProjetoPesquisa, ProjetoLinhaPesquisa> mapaProjetoLinhaAssociados = projetoLinhaPesquisaDao.findByProjetoPesquisaAno(SucupiraUtil.getIdsObjetos(somenteAssociados), 0);
				mapaProjetoLinhaPesquisa.putAll(mapaProjetoLinhaAssociados);
			}
			
			for(ProjetoPesquisa p : todosParaSalvar){
				
				AddContexto addContexto = coletaProjetoPesquisa(p, mapaProjetoLinhaPesquisa.get(p));
				
				List<AddMembroProjeto> listaAddMembro = coletaMembroProjeto(info.getRelacionamentoDocente(), 
																			info.getRelacionamentoParticipanteExterno(), 
																			info.getPessoasDiscente(),
																			info.getRelacionamentoPosDoc(),
                                                                            info.getRelacionamentoEgresso(),
																			info.getMembrosProjeto().get(p), 
																			addContexto);
				addContexto.setAddMembros(listaAddMembro);
				
				List<AddFinanciadorProjeto> listaAddFinanciador = coletaFinanciadores(info.getFinanciadoresProjeto().get(p), addContexto);
				addContexto.setAddFinanciadores(listaAddFinanciador);

//				if(ValidatorUtil.isEmpty(addContexto.getAddMembros())) {
//				    throw new NegocioException("Projeto '"+addContexto.getNomeProjeto()+"' não possui membros.");
//                }
				
				getDadosEnvioColeta().getListaAddContexto().add(addContexto);
				
			}
			
		}
		
		
	}

	/**
	 * Coleta os dados do projeto de pesquisa
	 * @param projeto
	 * @param projetoLinhaPesquisa
	 * @return
	 */
	public AddContexto coletaProjetoPesquisa(ProjetoPesquisa projeto, ProjetoLinhaPesquisa projetoLinhaPesquisa) {
		AddContexto addContexto = new AddContexto();
		
		if(projetoLinhaPesquisa != null){
			
			LinhaPesquisa linhaPesquisa = projetoLinhaPesquisa.getLinhaPesquisa();
			AreaConcentracaoPrograma areaConcentracao = linhaPesquisa.getAreaConcentracaoPrograma();
			
			if(!isEmpty(areaConcentracao)){
				addContexto.setIdAreaConcentracao(areaConcentracao.getId());
				addContexto.setNomeAreaConcentracao(areaConcentracao.getNome().trim());
				addContexto.setDataInicioArea(areaConcentracao.getDataInclusao());
				addContexto.setDataFimArea(areaConcentracao.getDataExclusao());
			}
			
			addContexto.setIdLinhaPesquisa(linhaPesquisa.getId());
			addContexto.setNomeLinhaPesquisa(linhaPesquisa.getNome().trim());
			addContexto.setDataInicioLinha(linhaPesquisa.getDhInicio());
			addContexto.setDataFimLinha(linhaPesquisa.getDhFim());
			if(linhaPesquisa.getDescricao() != null){
				addContexto.setDescricaoLinhaPesquisa(linhaPesquisa.getDescricao().trim());
			}
			
		}
		
		addContexto.setIdProjeto(projeto.getId());
		addContexto.setNomeProjeto(projeto.getNome().trim());
		addContexto.setDescricaoProjeto(projeto.getDescricao().trim());
		addContexto.setQtdAlunosEspecializacao(projeto.getQtdAlunosEspecializacao());
		addContexto.setIdNaturezaPesquisa(projeto.getNatureza().getId());
		addContexto.setNomeNaturezaProjeto(projeto.getNatureza().getNome());
		addContexto.setDataInicio(projeto.getDataInicio());
		addContexto.setDataFim(projeto.getSituacao().isInativo() ? projeto.getSituacaoAtual().getDataSituacao() : null);
		addContexto.setDataSituacaoAtual(projeto.getSituacaoAtual().getDataSituacao());
		addContexto.setIdTipoSituacaoAtual(projeto.getSituacao().getId());
		addContexto.setNomeTipoSituacaoAtual(projeto.getSituacao().getNome());
		
		return addContexto;
	}
	
	/**
	 * Método responsável pelas informações referentes ao Membro de Projeto
	 * @param mapaDocente
	 * @param mapaParticipante
	 * @param mapaDiscente
	 * @param membros
	 * @param addContexto
	 * @return
	 */
	public List<AddMembroProjeto> coletaMembroProjeto(	Map<RelacionamentoPessoa, Docente> mapaDocente, 
														Map<RelacionamentoPessoa, ParticipanteProgramaIes> mapaParticipante,
														Map<Pessoa, List<Discente>> mapaPessoaDiscente,
														Map<RelacionamentoPessoa, PosDoc> mapaPosDoc,
                                                        Map<RelacionamentoPessoa, Egresso> mapaEgresso,
														List<MembroProjeto> membros,
														AddContexto addContexto) {
		
		List<AddMembroProjeto> listaAddMembro = new ArrayList<>();
		
		if(isNotEmpty(membros)){

			for(MembroProjeto membro : membros){
				AddMembroProjeto addMembro = new AddMembroProjeto();
				addMembro.setIdMembroProjeto(membro.getId());
				addMembro.setResponsavelProjeto(membro.isResponsavelProjeto());
				addMembro.setDataInicio(membro.getDataInicio());
				addMembro.setDataFim(membro.getDataFim());
				addMembro.setAddContexto(addContexto);
				
				if(membro.getRelacionamento().isDocente()){
					
					Docente docente = mapaDocente.get(membro.getRelacionamento());
					if(isNotEmpty(docente) && docente.getId() == membro.getDocente().getId()){
						addMembro.setIdDocente(docente.getId());
					}
				
				}else if(membro.getRelacionamento().isDiscente()){

					List<Discente> discentes = mapaPessoaDiscente.get(membro.getPessoa());
					if(isNotEmpty(discentes) && discentes.contains(membro.getDiscente())){
						addMembro.setIdDiscente(membro.getDiscente().getId());
					}
				
				}else if(membro.getRelacionamento().isParticipanteExterno()){
					
					ParticipanteProgramaIes participante = mapaParticipante.get(membro.getRelacionamento());
					if(isNotEmpty(participante) && participante.getId() == membro.getPartExterno().getId()){
						addMembro.setIdParticipante(participante.getId());
					}
					
				} else if (membro.getRelacionamento().isPosDoc()) {
					PosDoc posDoc = mapaPosDoc.get(membro.getRelacionamento());
					if (isNotEmpty(posDoc) && posDoc.getId() == membro.getPosDoc().getId())
						addMembro.setIdPosDoc(posDoc.getId());
				} else if (membro.getRelacionamento().isEgresso()) {
                    Egresso egresso = mapaEgresso.get(membro.getRelacionamento());
                    if (isNotEmpty(egresso) && egresso.getId() == membro.getEgresso().getId())
                        addMembro.setIdEgresso(egresso.getId());
                }
				
				//Só adiciona se tiver alguma pessoa preenchida
				if(isNotEmpty(addMembro.getIdDiscente()) || isNotEmpty(addMembro.getIdDocente()) ||
                        isNotEmpty(addMembro.getIdParticipante()) || isNotEmpty(addMembro.getIdPosDoc()) || isNotEmpty(addMembro.getIdEgresso()) ){
					listaAddMembro.add(addMembro);
				}
			}
		}
		
		return listaAddMembro;
	}
	
	/**
	 * Método responsável pelas informações referentes aos Financiadores
	 * de projeto
	 * 
	 * @param info
	 * @param financiadores
	 * @throws DAOException
	 */
	private List<AddFinanciadorProjeto> coletaFinanciadores(Collection<FinanciadorProjeto> financiadores, AddContexto addContexto) {
		List<AddFinanciadorProjeto> listaAddFinanciadorProjeto = new ArrayList<>();
		
		if(isNotEmpty(financiadores)){
			for(FinanciadorProjeto fp: financiadores){
				
				AddFinanciadorProjeto addFinanciadorProjeto = coletaFinanciador(addContexto, fp);
				listaAddFinanciadorProjeto.add(addFinanciadorProjeto);
				
			}
		}
		
		return listaAddFinanciadorProjeto;
	}

	/**
	 * Responsável por coletar as informações de um financiador de projeto
	 * @param addContexto
	 * @param fp
	 * @return
	 */
	public AddFinanciadorProjeto coletaFinanciador(AddContexto addContexto, FinanciadorProjeto fp) {
		AddFinanciadorProjeto addFinanciadorProjeto = new AddFinanciadorProjeto();
		addFinanciadorProjeto.setIdFinanciadorProjeto(fp.getId());
		addFinanciadorProjeto.setIdProgramaFinanciador(fp.getProgramaFinanciador().getId());
		addFinanciadorProjeto.setIdNaturezaFinanciamento(fp.getNatureza().getId());
		addFinanciadorProjeto.setNomeNaturezaFinanciamento(fp.getNatureza().getDenominacao());
		addFinanciadorProjeto.setDataInicio(fp.getDataInicio());
		addFinanciadorProjeto.setDataFim(fp.getDataFim());
		addFinanciadorProjeto.setAddContexto(addContexto);
		return addFinanciadorProjeto;
	}
	
	/**
	 * Preenche as informações necessárias para o envio do coleta
	 * @param projetos
	 * @return
	 */
	private InformacoesContextoEnvioColeta preencherInfo(List<ProjetoPesquisa> projetos) {
		List<Long> idsProjeto = SucupiraUtil.getIdsObjetos(projetos);
		
		InformacoesContextoEnvioColeta info = new InformacoesContextoEnvioColeta();
		info.setMembrosProjeto(projetoDao.findMembros(idsProjeto, getAnoBaseCalendario()));
		info.setFinanciadoresProjeto(projetoDao.findFinanciadores(idsProjeto, getAnoBaseCalendario()));
		
		if(isNotEmpty(info.getMembrosProjeto())){
			
			HashSet<Long> idsPessoaDiscente = new HashSet<Long>();
			HashSet<Long> idsRelacionamentoDocente = new HashSet<Long>();
			HashSet<Long> idsRelacionamentoParticipante = new HashSet<Long>();
			HashSet<Long> idsRelacionamentoPosDoc = new HashSet<>();

            Map<RelacionamentoPessoa, Egresso> mapaRelacionamentoEgresso = new HashMap<RelacionamentoPessoa, Egresso>();
			
			for(List<MembroProjeto> membros : info.getMembrosProjeto().values()){
				for(MembroProjeto m : membros){
					if(m.getRelacionamento().isDiscente()){
						idsPessoaDiscente.add(m.getPessoa().getId());
					}
					if(m.getRelacionamento().isDocente()){
						idsRelacionamentoDocente.add(m.getRelacionamento().getId());
					}
					if(m.getRelacionamento().isParticipanteExterno()){
						idsRelacionamentoParticipante.add(m.getRelacionamento().getId());
					}

					if (m.getRelacionamento().isPosDoc())
						idsRelacionamentoPosDoc.add(m.getRelacionamento().getId());

                    if (m.getRelacionamento().isEgresso()) {
                        RelacionamentoPessoa rel = new RelacionamentoPessoa(m.getRelacionamento().getId());
                        Egresso egresso = new Egresso();
                        egresso.setId(m.getEgresso().getId());
                        mapaRelacionamentoEgresso.put(rel,egresso);
                    }
				}
			}
			
			if (isNotEmpty(idsPessoaDiscente)) {
				info.setPessoasDiscente(discenteColetaDao.findGeralPessoaDiscente(idsPessoaDiscente, null, getAnoBaseCalendario(), getIdPrograma(), 0));
			}
			if (isNotEmpty(idsRelacionamentoDocente)) {
				info.setRelacionamentoDocente(docenteColetaDao.findGeral(idsRelacionamentoDocente, getAnoBaseCalendario(), getIdPrograma(), 0));
			}
			if(isNotEmpty(idsRelacionamentoParticipante)){
				info.setRelacionamentoParticipanteExterno(participanteColetaDao.findGeral(idsRelacionamentoParticipante, getAnoBaseCalendario(), getIdPrograma(), 0));
			}
			if (isNotEmpty(idsRelacionamentoPosDoc)) {
                info.setRelacionamentoPosDoc(posDocColetaDao.findMapaRelacionamentoPosDoc(idsRelacionamentoPosDoc, getAnoBaseCalendario(), getIdPrograma()));
            }
            if (isNotEmpty(mapaRelacionamentoEgresso)) {
                info.setRelacionamentoEgresso(mapaRelacionamentoEgresso);
            }
		}
		
		return info;
	}


    /**
     * Preenche as informações necessárias para o envio do coleta
     * @param projetos
     * @return
     */
    private InformacoesContextoEnvioColeta preencherInfoProjetoAssociadoProducao(List<ProjetoPesquisa> projetos, InformacoesContextoEnvioColeta info) {
        List<Long> idsProjeto = SucupiraUtil.getIdsObjetos(projetos);


        Map<ProjetoPesquisa, List<MembroProjeto>> mapaProjetoMembros = projetoDao.findMembros(idsProjeto, 0);
        info.getMembrosProjeto().putAll((projetoDao.findMembros(idsProjeto, 0)));
        info.getFinanciadoresProjeto().putAll(projetoDao.findFinanciadores(idsProjeto, 0));

        if(isNotEmpty(mapaProjetoMembros)){

            HashSet<Long> idsPessoaDiscente = new HashSet<Long>();
            HashSet<Long> idsRelacionamentoDocente = new HashSet<Long>();
            HashSet<Long> idsRelacionamentoParticipante = new HashSet<Long>();
            HashSet<Long> idsRelacionamentoPosDoc = new HashSet<>();
            Map<RelacionamentoPessoa, Egresso> mapaRelacionamentoEgresso = new HashMap<RelacionamentoPessoa, Egresso>();

            for(List<MembroProjeto> membros : mapaProjetoMembros.values()){
                for(MembroProjeto m : membros){
                    if(m.getRelacionamento().isDiscente()){
                        idsPessoaDiscente.add(m.getPessoa().getId());
                    }
                    if(m.getRelacionamento().isDocente()){
                        idsRelacionamentoDocente.add(m.getRelacionamento().getId());
                    }
                    if(m.getRelacionamento().isParticipanteExterno()){
                        idsRelacionamentoParticipante.add(m.getRelacionamento().getId());
                    }

                    if (m.getRelacionamento().isPosDoc())
                    	idsRelacionamentoPosDoc.add(m.getRelacionamento().getId());
                    
                    if (m.getRelacionamento().isEgresso()) {
                        RelacionamentoPessoa rel = new RelacionamentoPessoa(m.getRelacionamento().getId());
                        Egresso egresso = new Egresso(m.getEgresso().getId());
                        mapaRelacionamentoEgresso.put(rel,egresso);
                    }
                }
            }

            if (isNotEmpty(idsPessoaDiscente)) {

                if(ValidatorUtil.isEmpty(info.getPessoasDiscente())) {
                    info.setPessoasDiscente(new HashMap<Pessoa, List<Discente>>());
                }

                info.getPessoasDiscente().putAll(discenteColetaDao.findGeralPessoaDiscente(idsPessoaDiscente, null, 0, getIdPrograma(), 0));
            }
            if (isNotEmpty(idsRelacionamentoDocente)) {

                if(ValidatorUtil.isEmpty(info.getRelacionamentoDocente())) {
                    info.setRelacionamentoDocente(new HashMap<RelacionamentoPessoa, Docente>());
                }

                info.getRelacionamentoDocente().putAll(docenteColetaDao.findGeral(idsRelacionamentoDocente, 0, getIdPrograma(), 0));
            }
            if(isNotEmpty(idsRelacionamentoParticipante)){

                if(ValidatorUtil.isEmpty(info.getRelacionamentoParticipanteExterno())) {
                    info.setRelacionamentoParticipanteExterno(new HashMap<RelacionamentoPessoa, ParticipanteProgramaIes>());
                }

                info.getRelacionamentoParticipanteExterno().putAll(participanteColetaDao.findGeral(idsRelacionamentoParticipante, 0, getIdPrograma(), 0));
            }

            if (isNotEmpty(idsRelacionamentoPosDoc)) {
            	if (isEmpty(info.getRelacionamentoPosDoc()))
            		info.setRelacionamentoPosDoc(new HashMap<RelacionamentoPessoa, PosDoc>());
            	info.getRelacionamentoPosDoc().putAll(posDocColetaDao.findMapaRelacionamentoPosDoc(idsRelacionamentoPosDoc, 0, getIdPrograma()));
			}
            
            if(isNotEmpty(mapaRelacionamentoEgresso)) {
            	if(isEmpty(info.getRelacionamentoEgresso()))
            		info.setRelacionamentoEgresso(new HashMap<RelacionamentoPessoa, Egresso>());
            	
            	info.getRelacionamentoEgresso().putAll(mapaRelacionamentoEgresso);            		
            }
        }

        return info;
    }




}
