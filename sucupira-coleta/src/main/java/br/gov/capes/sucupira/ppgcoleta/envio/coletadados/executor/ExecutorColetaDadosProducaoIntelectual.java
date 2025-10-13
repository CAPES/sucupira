package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.componente.ComponenteFormulario;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDetalheProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTrabalhoProducao;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DiscenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DocenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ParticipanteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.PosDocColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProducaoColetaDao;

/**
 * Executor responsável por extrair as informações das Produções Intelectuais para enviar o coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosProducaoIntelectual extends AbstractExecutorColetaDados {

	@Inject
	private ProducaoColetaDao producaoDao;
	
	@Inject
	private ComponenteFormulario componenteFormulario;
	
	@Inject
	private DiscenteColetaDao discenteColetaDao;
	
	@Inject
	private DocenteColetaDao docenteColetaDao;
	
	@Inject
	private ParticipanteColetaDao participanteColetaDao;

	@Inject
	private PosDocColetaDao posDocColetaDao;
	
	@Inject
	private TrabalhoConclusaoProducaoDao trabalhoProducaoDao;

	@Override
	public void executarColetaDados() {
		
		List<Producao> producoes = producaoDao.findByPrograma(getAnoBaseCalendario(), getIdPrograma(), 0);
		
		if(isNotEmpty(producoes)){
			
			InformacoesContextoEnvioColeta info = preencherInfo(producoes);
			HashMap<Long, FormularioProducao> mapFormulario = producaoDao.findDadosFormulario(CollectionUtil.getIds(producoes));
			
			for(Producao producao : producoes){

				producao.setFormulario(mapFormulario.get(producao.getId()));
				
				if(ValidatorUtil.isNotEmpty(producao.getFormulario())) {

					AddProducao addProducao = coletarProducao(producao);
				
					List<AddAutorProducao> listaAddAutor = coletarAutorProducao(info.getRelacionamentoDocente(), 
																				info.getRelacionamentoParticipanteExterno(), 
																				info.getPessoasDiscente(),
																				info.getRelacionamentoPosDoc(),
	                                                                            info.getRelacionamentoEgresso(),
																				producao.getAutores(), 
																				addProducao);
					addProducao.setAutores(listaAddAutor);
					
					List<AddDetalheProducao> listaAddDetalhe = coletarDetalheProducao(producao.getFormulario().getItens(), addProducao);
					addProducao.setDetalhes(listaAddDetalhe);
					
					List<AddTrabalhoProducao> trabalhosProducoes = coletarTrabalhosAssociadas(info.getTrabalhoConclusaoProducao().get(producao.getId()), addProducao);
					addProducao.setProducoesAssociadas(trabalhosProducoes);
					
					getDadosEnvioColeta().getListaAddProducao().add(addProducao);
				}
			}
			
		}
		
	}

	/**
	 * Coleta os dados da produção
	 * @param producao
	 */
	public AddProducao coletarProducao(Producao producao) {
		AddProducao addProducao = new AddProducao();
		addProducao.setAddProgramaIes(new AddProgramaIes());
		addProducao.getAddProgramaIes().setIdIes(producao.getInstituicaoEnsino().getId());
		addProducao.setIdProducao(producao.getId());
		addProducao.setNome(producao.getNome());
		addProducao.setDataProducao(producao.getDataProducao());
		addProducao.setTrabalhoVinculado(producao.isTrabalhoVinculado());
		addProducao.setIdTipoProducao(producao.getTipo().getId());
		addProducao.setTipoProducao(producao.getTipo().getNome());
		addProducao.setIdSubtipoProducao(producao.getSubtipo().getId());
		addProducao.setSubtipoProducao(producao.getSubtipo().getNome());
		addProducao.setIdFormulario(producao.getFormulario().getId());
		addProducao.setNomeFormulario(producao.getFormulario().getNome());
		addProducao.setOrienPrincipalPartBanca(false);
		
		if(isNotEmpty(producao.getProjeto()))
			addProducao.setIdProjetoPesquisa(producao.getProjeto().getId());
		else if(isNotEmpty(producao.getLinhaPesquisa()))
			addProducao.setIdLinhaPesquisa(producao.getLinhaPesquisa().getId());
		else if(isNotEmpty(producao.getAreaConcentracao()))
			addProducao.setIdAreaConcentracao(producao.getAreaConcentracao().getId());
		
		return addProducao;
	}
	
	/**
	 * Método responsável pelas informações referentes a Autores
	 * 
	 * @param info
	 * @param autores
	 * @param idProducao
	 */
	public List<AddAutorProducao> coletarAutorProducao(	Map<RelacionamentoPessoa, Docente> mapaDocente, 
														Map<RelacionamentoPessoa, ParticipanteProgramaIes> mapaParticipante,
														Map<Pessoa, List<Discente>> mapaPessoaDiscente,
														Map<RelacionamentoPessoa, PosDoc> mapaPosDoc,
                                                        Map<RelacionamentoPessoa, Egresso> mapaEgresso,
														Collection<AutorProducao> autores, 
														AddProducao addProducao){
		
		List<AddAutorProducao> listaAddAutor = new ArrayList<>();
		
		if(ValidatorUtil.isNotEmpty(autores)){
			for(AutorProducao autor: autores){
				AddAutorProducao addAutorProducao = new AddAutorProducao();
				addAutorProducao.setAddProducao(addProducao);
				addAutorProducao.setNumeroOrdem(autor.getNumeroOrdem());
				
				if(isNotEmpty(autor.getRelacionamento())){
					
					if(autor.getRelacionamento().isDocente()){
	
						Docente docente = mapaDocente.get(autor.getRelacionamento());
						if(isNotEmpty(docente)){
							addAutorProducao.setIdDocente(docente.getId());
						}
							
					}else if(autor.getRelacionamento().isDiscente()){
	
						List<Discente> listaDiscente = mapaPessoaDiscente.get(autor.getPessoa());
						if(isNotEmpty(listaDiscente)){

						    long idDiscente =  listaDiscente.get(0).getId();
						    //Salva o discente de maior nível como autor
						    if(temNivel(listaDiscente,GrauAcademico.DOUTORADO)) {
                                idDiscente =  getIdDiscentePorNivel(listaDiscente,GrauAcademico.DOUTORADO);
                            } else if(temNivel(listaDiscente,GrauAcademico.DOUTORADO_PROFISSIONAL)) {
                                idDiscente =  getIdDiscentePorNivel(listaDiscente,GrauAcademico.DOUTORADO_PROFISSIONAL);
                            } else if(temNivel(listaDiscente,GrauAcademico.MESTRADO_ACADEMICO)) {
                                idDiscente =  getIdDiscentePorNivel(listaDiscente, GrauAcademico.MESTRADO_ACADEMICO);
                            } else if(temNivel(listaDiscente,GrauAcademico.MESTRADO_PROFISSIONAL)) {
                                idDiscente =  getIdDiscentePorNivel(listaDiscente, GrauAcademico.MESTRADO_PROFISSIONAL);
                            } else if(temNivel(listaDiscente,GrauAcademico.BACHARELADO)) {
                                idDiscente =  getIdDiscentePorNivel(listaDiscente, GrauAcademico.BACHARELADO);
                            }
                            addAutorProducao.setIdDiscente(idDiscente);
						}
					
					}else if(autor.getRelacionamento().isParticipanteExterno()){
						
						ParticipanteProgramaIes participante = mapaParticipante.get(autor.getRelacionamento());
						if(isNotEmpty(participante)){
							addAutorProducao.setIdParticipante(participante.getId());
						}
						
					} else if (autor.getRelacionamento().isPosDoc()) {
						PosDoc posDoc = mapaPosDoc.get(autor.getRelacionamento());
						if (isNotEmpty(posDoc))
							addAutorProducao.setIdPosDoc(posDoc.getId());
					} else if (autor.getRelacionamento().isEgresso()) {
                        Egresso egresso = mapaEgresso.get(autor.getRelacionamento());
                        if (isNotEmpty(egresso))
                            addAutorProducao.setIdEgresso(egresso.getId());
                    }
				
				}else{
					
					addAutorProducao.setNomeAutor(autor.getNomeAutor());
					addAutorProducao.setAbreviatura(autor.getNomeAbntAutor());
					
					if(isNotEmpty(autor.getAreaConhecimento())){
						addAutorProducao.setIdAreaConhecimento(autor.getAreaConhecimento().getId());
						addAutorProducao.setNomeAreaConhecimento(autor.getAreaConhecimento().getNome());
					}
					if(isNotEmpty(autor.getNaturezaAtuacao())){
						addAutorProducao.setIdNaturezaAtuacao(autor.getNaturezaAtuacao().getId());
						addAutorProducao.setNomeNaturezaAtuacao(autor.getNaturezaAtuacao().getDenominacao());
					}
					if(isNotEmpty(autor.getPais())){
						addAutorProducao.setIdPais(autor.getPais().getId());
						addAutorProducao.setNomePais(autor.getPais().getNmPais());
					}
					
				}
				
				if(	isNotEmpty(addAutorProducao.getIdDocente()) || 
					isNotEmpty(addAutorProducao.getIdDiscente()) || 
					isNotEmpty(addAutorProducao.getIdParticipante()) ||
					isNotEmpty(addAutorProducao.getIdPosDoc()) ||
                    isNotEmpty(addAutorProducao.getIdEgresso()) ||
					(
						isNotEmpty(autor.getNomeAutor()) && isNotEmpty(autor.getNomeAbntAutor())
					)
				){
					listaAddAutor.add(addAutorProducao);
				}
			}
			
		}
		
		return listaAddAutor;
	}

	private boolean temNivel(List<Discente> listaDiscente, Long idGrauAcademico) {
        for(Discente d : listaDiscente) {
            if(d.getGrauAcademico().getId() == idGrauAcademico.longValue()) {
                return true;
            }
        }
        return false;
    }
    private Long getIdDiscentePorNivel(List<Discente> listaDiscente, Long idGrauAcademico) {
	    for(Discente d : listaDiscente) {
            if(d.getGrauAcademico().getId() == idGrauAcademico.longValue()) {
                return d.getId();
            }
        }
	    return null;
    }
	
	/**
	 * Método responsável pelas informações do Detalhe de Produção
	 * @param itens
	 * @param addProducao
	 * @return
	 */
	public List<AddDetalheProducao> coletarDetalheProducao(Collection<ItemFormularioProducao> itens, AddProducao addProducao) {
		List<AddDetalheProducao> listaAddDetalheProducao = new ArrayList<>();
		if(ValidatorUtil.isNotEmpty(itens)){
			for(ItemFormularioProducao item : itens){

				AddDetalheProducao addDetalheProducao = coletarItemFormulario(addProducao, item);
				listaAddDetalheProducao.add(addDetalheProducao);

			}
		}
		return listaAddDetalheProducao;
	}

	/**
	 * Método usado para coletar um item de formulário e transformar em um {@link AddDetalheProducao}
	 * @param addProducao
	 * @param item
	 * @return
	 */
	public AddDetalheProducao coletarItemFormulario(AddProducao addProducao, ItemFormularioProducao item) {
		AddDetalheProducao addDetalheProducao = new AddDetalheProducao();
		
		addDetalheProducao.setAddProducao(addProducao);
		addDetalheProducao.setOrdemItem(item.getNumeroOrdem());
		addDetalheProducao.setIdItemFormulario(item.getId());
		addDetalheProducao.setItemFormulario(item.getLabel());
		addDetalheProducao.setIdValorItem(item.getValorItem().getId());
		addDetalheProducao.setValorItem(componenteFormulario.getValorOrDefault(item.getValorItem()));
		addDetalheProducao.setMascara(item.getMascara());
		
		addDetalheProducao.setIdTipoDado(item.getTipoDado().getId());
		addDetalheProducao.setIdLista(getIdLista(item));
		addDetalheProducao.setIdValorLista(item.getValorItem().getIdValorClasse());
		
		if(isNotEmpty(item.getTipoDado())){
			addDetalheProducao.setClasse(item.getTipoDado().getClasse());
		}
		return addDetalheProducao;
	}
	
	private long getIdLista(ItemFormularioProducao item){
		long idLista = 0;
		
		if(!isEmpty(item.getValorItem().getListaValorItem()))
			idLista = item.getValorItem().getListaValorItem().getId();
		else if(!isEmpty(item.getListaValor()))
			idLista = item.getListaValor().getId();
		
		return idLista;
	}
	
	private InformacoesContextoEnvioColeta preencherInfo(List<Producao> producoes) {
		
		HashSet<Long> idsRelacionamentoDocente = new HashSet<Long>();
		HashSet<Long> idsRelacionamentoParticipante = new HashSet<Long>();
		HashSet<Long> idsPessoaDiscente = new HashSet<Long>();
		HashSet<Long> idsRelacionamentosPosDoc = new HashSet<>();
		HashSet<Long> idsProducoes = new HashSet<>();

        Map<RelacionamentoPessoa, Egresso> mapaRelacionamentoEgresso = new HashMap<RelacionamentoPessoa,Egresso>();

        for(Producao p : producoes){
			if(isNotEmpty(p.getAutores())){
				for(AutorProducao autor : p.getAutores()){
					
					if(isNotEmpty(autor.getRelacionamento())){
						if(autor.getRelacionamento().isDiscente()){
							idsPessoaDiscente.add(autor.getPessoa().getId());
						}
						if(autor.getRelacionamento().isDocente()){
							idsRelacionamentoDocente.add(autor.getRelacionamento().getId());
						}
						if(autor.getRelacionamento().isParticipanteExterno()){
							idsRelacionamentoParticipante.add(autor.getRelacionamento().getId());
						}

						if (autor.getRelacionamento().isPosDoc())
							idsRelacionamentosPosDoc.add(autor.getRelacionamento().getId());

                        if (autor.getRelacionamento().isEgresso())
                            mapaRelacionamentoEgresso.put(autor.getRelacionamento(),autor.getEgresso());
					}
					
				}
			}
		}
		
		InformacoesContextoEnvioColeta info = new InformacoesContextoEnvioColeta();
		
		for(Producao p : producoes) {
			idsProducoes.add(p.getId());
		}
		
		info.setTrabalhoConclusaoProducao(trabalhoProducaoDao.findByProducaoAno(idsProducoes, getAnoBaseCalendario()));
		
		if(isNotEmpty(idsPessoaDiscente)){
			info.setPessoasDiscente(discenteColetaDao.findGeralPessoaDiscente(idsPessoaDiscente, null, getAnoBaseCalendario(), getIdPrograma(), 0));
		}
		if(isNotEmpty(idsRelacionamentoDocente)){
			info.setRelacionamentoDocente(docenteColetaDao.findGeral(idsRelacionamentoDocente, getAnoBaseCalendario(), getIdPrograma(), 0));
		}
		if(isNotEmpty(idsRelacionamentoParticipante)){
			info.setRelacionamentoParticipanteExterno(participanteColetaDao.findGeral(idsRelacionamentoParticipante, getAnoBaseCalendario(), getIdPrograma(), 0));
		}

		if (isNotEmpty(idsRelacionamentosPosDoc))
			info.setRelacionamentoPosDoc(posDocColetaDao.findMapaRelacionamentoPosDoc(idsRelacionamentosPosDoc, getAnoBaseCalendario(), getIdPrograma()));

		if(ValidatorUtil.isNotEmpty(mapaRelacionamentoEgresso)) {
		    info.setRelacionamentoEgresso(mapaRelacionamentoEgresso);
        }
		
		return info;
	}
	
	private List<AddTrabalhoProducao> coletarTrabalhosAssociadas(List<TrabalhoConclusaoProducao> trabConclusaoProd, AddProducao addProducao) {
		
		List<AddTrabalhoProducao> lista = new ArrayList<>();
		
		if(isNotEmpty(trabConclusaoProd)){
			for(TrabalhoConclusaoProducao tcp : trabConclusaoProd){
		
				AddTrabalhoProducao add = new AddTrabalhoProducao();
				add.setAddProducao(addProducao);
				add.setIdTrabalhoConclusaoProducao(tcp.getId());
				add.setIdProducaoIntelectual(tcp.getProducao().getId());
				add.setIdTrabalhoConclusao(tcp.getTrabalhoConclusao().getId());
				
				lista.add(add);
				
			}
		}
		
		return lista;
	}
		
}
