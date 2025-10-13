package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.BancaExaminadora;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddBancaProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciadorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacaoTcc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProgramaIes;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTrabalhoProducao;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.BancaExaminadoraColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DiscenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DocenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ParticipanteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.PosDocColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.TrabalhoConclusaoColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.TrabalhoConclusaoFinanciadorColetaDao;

/**
 * Executor responsável por extrair as informações dos Trabalhos de Conclusão para enviar o coleta
 * 
 * @author Jusabe Samuel
 *
 */
public class ExecutorColetaDadosTrabalhoConclusao extends AbstractExecutorColetaDados {

	@Inject
	private TrabalhoConclusaoColetaDao trabalhoDao;
	
	@Inject
	private TrabalhoConclusaoProducaoDao trabalhoProducaoDao;
	
	@Inject
	private BancaExaminadoraColetaDao bancaExaminadoraColetaDao;
	
	@Inject
	private DiscenteColetaDao discenteColetaDao;
	
	@Inject
	private DocenteColetaDao docenteColetaDao;
	
	@Inject
	private ParticipanteColetaDao participanteColetaDao;
	
	@Inject
	private TrabalhoConclusaoFinanciadorColetaDao trabalhoConclusaoFinanciadorColetaDao;

	@Inject
	private PosDocColetaDao posDocColetaDao;
	
	@Override
	public void executarColetaDados() throws Exception {

		List<TrabalhoConclusao> trabalhos = trabalhoDao.findByPrograma(getAnoBaseCalendario(), getIdPrograma(), 0);
		
		if(isNotEmpty(trabalhos)){
			
			InformacoesContextoEnvioColeta info = preencherInfo(trabalhos);
			
			for(TrabalhoConclusao t : trabalhos){
				
				AddProducao addProducao = coletaTrabalhoConclusao(t);
				
				AddAutorProducao addAutorPrincipal = coletaAutor(info.getPessoasDiscente().get(t.getAutorSelecionado().getPessoa()), t.getAutorSelecionado(), addProducao);
				if (addAutorPrincipal == null)
					throw new NegocioException("O autor do trabalho de conclusão "+addProducao.getNome()+" não foi encontrado.");
				
				addProducao.setAddAutorPrincipal(addAutorPrincipal);
				
				AddOrientacaoTcc addOrientacaoTcc = coletaOrientadorTcc(t.getOrientador(), addProducao);
				addProducao.setAddOrientacaoTcc(addOrientacaoTcc);
				
				List<AddBancaProducao> listaBancaExaminadora = coletaBancaExaminadora(	info.getBancaExaminadora().get(t),
																						info.getRelacionamentoDocente(),
																						info.getPessoasDiscente(),
																						info.getRelacionamentoParticipanteExterno(),
																						info.getRelacionamentoPosDoc(),
                                                                                        info.getRelacionamentoEgresso(),
																						addProducao);
				addProducao.setBanca(listaBancaExaminadora);
				
				List<AddFinanciadorProducao> listaAddFinanciadores = coletaFinanciadores(info.getFinanciadoresTrabalho().get(t), addProducao);
				addProducao.setFinanciadores(listaAddFinanciadores);
				
				List<AddTrabalhoProducao> listaAddTrabalhoProducao = coletaProducoesAssociadas(info.getTrabalhoConclusaoProducao().get(t.getId()), addProducao);
				addProducao.setProducoesAssociadas(listaAddTrabalhoProducao);
				
				getDadosEnvioColeta().getListaAddTrabalhoConclusao().add(addProducao);
				
			}
			
		}
		
	}

	/**
	 * Coleta os dados do trabalho de conclusão
	 * @param trabalho
	 */
	public AddProducao coletaTrabalhoConclusao(TrabalhoConclusao trabalho) {
		
		AddProducao addProducao = new AddProducao();
		addProducao.setAddProgramaIes(new AddProgramaIes());
		
		addProducao.getAddProgramaIes().setIdIes(trabalho.getProducao().getInstituicaoEnsino().getId());
		addProducao.setIdProducao(trabalho.getId());
		addProducao.setNome(trabalho.getProducao().getNome());
		addProducao.setDataProducao(trabalho.getProducao().getDataProducao());
		addProducao.setIdTipoProducao(trabalho.getProducao().getTipo().getId());
		addProducao.setTipoProducao(trabalho.getProducao().getTipo().getNome());
		addProducao.setIdSubtipoProducao(trabalho.getProducao().getSubtipo().getId());
		addProducao.setSubtipoProducao(trabalho.getProducao().getSubtipo().getNome());
		addProducao.setDataDefesa(trabalho.getProducao().getDataProducao());
		addProducao.setResumo(trabalho.getTxResumo());
		addProducao.setPalavrasCrave(trabalho.getTxPalavraChave());
		addProducao.setTextoAbstract(trabalho.getTxAbstract());
		addProducao.setKeywords(trabalho.getTxKeyword());
		addProducao.setVolume(trabalho.getQtVolume());
		addProducao.setPaginas(trabalho.getQtPagina() != null ? trabalho.getQtPagina() : 0);
		addProducao.setIdIdioma(trabalho.getIdioma().getId());
		addProducao.setIdioma(trabalho.getIdioma().getNmIdioma());
		addProducao.setBibliotecaDepositaria(trabalho.getDsBibliotecaDepositaria());
		addProducao.setTrabalhoMesmaArea(trabalho.isMesmaArea());
		addProducao.setOrienPrincipalPartBanca(trabalho.isOrienPrincipalPartBanca());
		addProducao.setIdArquivo(trabalho.getIdArquivo());
		addProducao.setDivulgacaoAutorizada(trabalho.isDivulgacaoAutorizada());
		
		if(isNotEmpty(trabalho.getProducao().getProjeto()))
			addProducao.setIdProjetoPesquisa(trabalho.getProducao().getProjeto().getId());
		else if(isNotEmpty(trabalho.getProducao().getLinhaPesquisa()))
			addProducao.setIdLinhaPesquisa(trabalho.getProducao().getLinhaPesquisa().getId());
		else if(isNotEmpty(trabalho.getProducao().getAreaConcentracao()))
			addProducao.setIdAreaConcentracao(trabalho.getProducao().getAreaConcentracao().getId());
		
		if(isNotEmpty(trabalho.getAtividadeAtuacao())){
			addProducao.setIdTipoVinculo(trabalho.getAtividadeAtuacao().getTpVinculo());
			addProducao.setTipoVinculo(trabalho.getAtividadeAtuacao().getDsTpVinculo());
			addProducao.setIdTipoEntidade(trabalho.getAtividadeAtuacao().getTipoEntidadeAtuacao().getId());
			addProducao.setTipoEntidade(trabalho.getAtividadeAtuacao().getTipoEntidadeAtuacao().getNmTipoEntidade());
			addProducao.setIdAtividadeAtuacao(trabalho.getAtividadeAtuacao().getId());
			addProducao.setIdExpectativaAtuacao(trabalho.getAtividadeAtuacao().getTipoExpectativaAtuacao().getId());
			addProducao.setExpectativaAtuacao(trabalho.getAtividadeAtuacao().getTipoExpectativaAtuacao().getNmExpectativaAtuacao());
		}
		
		return addProducao;
	}
	
	/**
	 * Método que preenche as variáveis das produções associadas ao trabalho
	 * @param producoesAssociadas
	 * @param addProducao
	 * @return
	 */
	public List<AddTrabalhoProducao> coletaProducoesAssociadas(Collection<TrabalhoConclusaoProducao> producoesAssociadas, AddProducao addProducao) {

		List<AddTrabalhoProducao> lista = new ArrayList<>();
		
		if(isNotEmpty(producoesAssociadas)){
			for(TrabalhoConclusaoProducao tcp : producoesAssociadas){
		
				AddTrabalhoProducao add = new AddTrabalhoProducao();
				add.setAddTrabalhoConclusao(addProducao);
				add.setIdTrabalhoConclusaoProducao(tcp.getId());
				add.setIdProducaoIntelectual(tcp.getProducao().getId());
				add.setIdTrabalhoConclusao(tcp.getTrabalhoConclusao().getId());
				
				lista.add(add);
				
			}
		}
		
		return lista;
	}

	/**
	 * Método responsável pelas informações referentes ao Autor
	 * @param discentes
	 * @param autor
	 * @param addProducao
	 * @return
	 */
	public AddAutorProducao coletaAutor(List<Discente> discentes, AutorProducao autor, AddProducao addProducao){
		AddAutorProducao addAutorProducao = new AddAutorProducao();
		addAutorProducao.setAddProducao(addProducao);
		addAutorProducao.setNumeroOrdem(autor.getNumeroOrdem());
		
		for(Discente discente : discentes){
				if(discente.getGrauAcademico().isDoutoradoAcademicoOrProfissional()){
					addAutorProducao.setIdDiscente(discente.getId());
			}else{
				if(discente.getGrauAcademico().isMestradoAcademicoOrProfissional()){
					addAutorProducao.setIdDiscente(discente.getId());
				}
			}
		}
		
		if(addAutorProducao.getIdDiscente() > 0){
			return addAutorProducao;
		}
		
		return null;
	}
	
	/**
	 * Método responsável pelas informações referentes a Membros da Banca
	 * @param membrosBanca
	 * @param relacionamentoDocente
	 * @param relacionamentoDiscente
	 * @param relacionamentoParticipante
	 * @param addProducao
	 * @return
	 */
	public List<AddBancaProducao> coletaBancaExaminadora(HashSet<BancaExaminadora> membrosBanca, 
										Map<RelacionamentoPessoa, Docente> relacionamentoDocente,
										Map<Pessoa, List<Discente>> pessoaDiscente,
										Map<RelacionamentoPessoa, ParticipanteProgramaIes> relacionamentoParticipante,
										Map<RelacionamentoPessoa, PosDoc> relacionamentoPosDoc,
                                        Map<RelacionamentoPessoa, Egresso> relacionamentoEgresso,
										AddProducao addProducao){

		List<AddBancaProducao> listaAddBancaProducao = new ArrayList<AddBancaProducao>();
		
		if(isNotEmpty(membrosBanca)){
			for(BancaExaminadora membro: membrosBanca){
				
				AddBancaProducao addMembro = new AddBancaProducao();
				addMembro.setIdProducao(membro.getTrabalhoConclusao().getId());
				addMembro.setAddProducao(addProducao);
				
				if(membro.getRelacionamentoPessoa().isDocente()){
					
					Docente docente = relacionamentoDocente.get(membro.getRelacionamentoPessoa());
					if(isNotEmpty(docente)){
						addMembro.setIdDocente(docente.getId());
					}
					
				}else if(membro.getRelacionamentoPessoa().isParticipanteExterno()) {

					ParticipanteProgramaIes participante = relacionamentoParticipante.get(membro.getRelacionamentoPessoa());
					if (isNotEmpty(participante)) {
						addMembro.setIdParticipante(participante.getId());
					}
				} else if (membro.getRelacionamentoPessoa().isPosDoc()) {
                    PosDoc posDoc = relacionamentoPosDoc.get(membro.getRelacionamentoPessoa());
                    if (isNotEmpty(posDoc)) addMembro.setIdPosDoc(posDoc.getId());

                } else if (membro.getRelacionamentoPessoa().isEgresso()) {
                    Egresso egresso = relacionamentoEgresso.get(membro.getRelacionamentoPessoa());
                    if (isNotEmpty(egresso)) {
                        addMembro.setIdEgresso(egresso.getId());
                    }
				}else if (membro.getRelacionamentoPessoa().isDiscente()){
					
					List<Discente> discentes = pessoaDiscente.get(membro.getPessoa());
					if(isNotEmpty(discentes) && discentes.contains(membro.getDiscente())){
						addMembro.setIdDiscente(membro.getDiscente().getId());
					}
				}
				//Só adicionar se tiver alguma pessoa vinculada
				if(isNotEmpty(addMembro.getIdDiscente()) || isNotEmpty(addMembro.getIdDocente()) ||
                        isNotEmpty(addMembro.getIdParticipante()) || isNotEmpty(addMembro.getIdPosDoc()) || isNotEmpty(addMembro.getIdEgresso()) ){
					listaAddBancaProducao.add(addMembro);
				}
			}
			
		}
		
		return listaAddBancaProducao;
		
	}
	
	/**
	 * Método responsável pelas informações dos dados dos Financiadores
	 * @param financiadores
	 * @param addProducao
	 */
	public List<AddFinanciadorProducao> coletaFinanciadores(Collection<TrabalhoConclusaoFinanciador> financiadores, AddProducao addProducao){

		List<AddFinanciadorProducao> listaAddFinanciadorProducao = new ArrayList<AddFinanciadorProducao>();
		
		if(isNotEmpty(financiadores)){
			for(TrabalhoConclusaoFinanciador f: financiadores){
				
				if(isEmpty(f.getProgramaFinanciador())){
					continue;
				}
				
				AddFinanciadorProducao addFinanciadorProducao = new AddFinanciadorProducao();
				addFinanciadorProducao.setAddProducao(addProducao);
				addFinanciadorProducao.setQtdMeses(f.getQtMeses());
				addFinanciadorProducao.setIdProducao(f.getTrabalhoConclusao().getId());
				addFinanciadorProducao.setQtdMeses(f.getQtMeses());
				addFinanciadorProducao.setIdProgramaFinanciador(f.getProgramaFinanciador().getId());
				
				listaAddFinanciadorProducao.add(addFinanciadorProducao);
				
			}
		}
		
		return listaAddFinanciadorProducao;
	}
	
	/**
	 * Método responsável pelas informações dos dados referentes ao Orientador
	 * @param orientador
	 * @param addProducao
	 * @return
	 */
	public AddOrientacaoTcc coletaOrientadorTcc(TrabalhoConclusaoOrientador orientador, AddProducao addProducao){
		AddOrientacaoTcc addOrientadorTcc = new AddOrientacaoTcc();
		addOrientadorTcc.setAddProducao(addProducao);
		addOrientadorTcc.setAddOrientacao(new AddOrientacao());
		addOrientadorTcc.getAddOrientacao().setIdOrientacao(orientador.getOrientacao().getId());
		addOrientadorTcc.setPrincipal(true);
		
		return addOrientadorTcc;
	}
	
	/**
	 * Preenche os dados necessários para o envio do coleta
	 * @param trabalhos
	 * @return
	 */
	private InformacoesContextoEnvioColeta preencherInfo(List<TrabalhoConclusao> trabalhos) {
		HashSet<Long> idsPessoaDiscente = new HashSet<Long>();
		HashSet<Long> idsTrabalhoConclusao = new HashSet<Long>();
		
		for(TrabalhoConclusao trabalho : trabalhos){
			idsTrabalhoConclusao.add(trabalho.getId());
			if(isNotEmpty(trabalho.getAutorSelecionado())){
				idsPessoaDiscente.add(trabalho.getAutorSelecionado().getPessoa().getId());
			}
		}
		
		InformacoesContextoEnvioColeta info = new InformacoesContextoEnvioColeta();
		info.setBancaExaminadora(bancaExaminadoraColetaDao.findGeral(idsTrabalhoConclusao, getIdPrograma()));
		info.setFinanciadoresTrabalho(trabalhoConclusaoFinanciadorColetaDao.findGeral(idsTrabalhoConclusao));
		info.setTrabalhoConclusaoProducao(trabalhoProducaoDao.findByTrabalhoConclusaoAno(idsTrabalhoConclusao, getAnoBaseCalendario()));
		
		if(isNotEmpty(info.getBancaExaminadora())){
			
			HashSet<Long> idsRelacionamentoDocente = new HashSet<Long>();
			HashSet<Long> idsRelacionamentoParticipante = new HashSet<Long>();
			HashSet<Long> idsRelacionamentoPosDoc = new HashSet<>();

            Map<RelacionamentoPessoa, Egresso> mapaRelacionamentoEgresso = new HashMap<RelacionamentoPessoa, Egresso>();
			
			for(HashSet<BancaExaminadora> listaBanca : info.getBancaExaminadora().values()){
				for(BancaExaminadora banca : listaBanca){
					if(banca.getRelacionamentoPessoa().isDiscente()){
						idsPessoaDiscente.add(banca.getPessoa().getId());
					}
					if(banca.getRelacionamentoPessoa().isDocente()){
						idsRelacionamentoDocente.add(banca.getRelacionamentoPessoa().getId());
					}
					if(banca.getRelacionamentoPessoa().isParticipanteExterno()){
						idsRelacionamentoParticipante.add(banca.getRelacionamentoPessoa().getId());
					}

					if (banca.getRelacionamentoPessoa().isPosDoc())
						idsRelacionamentoPosDoc.add(banca.getRelacionamentoPessoa().getId());

                    if (banca.getRelacionamentoPessoa().isEgresso()) {
                        mapaRelacionamentoEgresso.put(banca.getRelacionamentoPessoa(), banca.getEgresso());
                    }
				}
			}
			
			if(isNotEmpty(idsRelacionamentoDocente)){
				info.setRelacionamentoDocente(docenteColetaDao.findGeral(idsRelacionamentoDocente, getAnoBaseCalendario(), getIdPrograma(), 0));
			}
			if(isNotEmpty(idsRelacionamentoParticipante)){
				info.setRelacionamentoParticipanteExterno(participanteColetaDao.findGeral(idsRelacionamentoParticipante, getAnoBaseCalendario(), getIdPrograma(), 0));
			}

			if (isNotEmpty(idsRelacionamentoPosDoc))
				info.setRelacionamentoPosDoc(posDocColetaDao.findMapaRelacionamentoPosDoc(idsRelacionamentoPosDoc, getAnoBaseCalendario(), getIdPrograma()));

            if (isNotEmpty(mapaRelacionamentoEgresso))
                info.setRelacionamentoEgresso(mapaRelacionamentoEgresso);
		}
		
		if(isNotEmpty(idsPessoaDiscente)){
			info.setPessoasDiscente(discenteColetaDao.findGeralPessoaDiscente(idsPessoaDiscente, null, getAnoBaseCalendario(), getIdPrograma(), 0));
		}
		
		return info;
	}
}
