package br.gov.capes.sucupira.pcn.negocio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaPoloDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.AssociacaoCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPolo;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoHistoricoCurso;
import br.gov.capes.sucupira.pcn.helper.PropostaProgramaHelper;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve os 
 * cursos vinculados à proposta
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorPropostaCurso extends ProcessadorSucupira{
	
	@Inject
	private PropostaProgramaDao dao;
	
	@Inject
	private PropostaInstituicaoEnsinoDao daoPropostaIes;
	
	@Inject
	private ProgramaInstituicaoEnsinoDao daoProgramaIes;
	
	@Inject
	private CursoDao daoCurso;
	
	/**
	 * Responsável por cadastrar as propostas de cursos.
	 * 
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public void cadastrar(PropostaPrograma proposta) throws NegocioException, DAOException{
		validate(proposta);
		
		if (ValidatorUtil.isNotEmpty(proposta.getModalidadeEnsino())){
			dao.updateField(PropostaPrograma.class, proposta.getId(), "modalidadeEnsino", proposta.getModalidadeEnsino());
		}
		
		if(ValidatorUtil.isEmpty(proposta.getPrograma())){
			if(!ValidatorUtil.isEmpty(proposta.getAreaConhecimentoSubmissao()) && !ValidatorUtil.isEmpty(proposta.getAreaAvaliacaoSubmissao())){
				dao.updateFields(PropostaPrograma.class, proposta.getId(), 
						new String[]{"areaConhecimentoSubmissao", "areaAvaliacaoSubmissao"}, 
						new Object[]{proposta.getAreaConhecimentoSubmissao(), proposta.getAreaAvaliacaoSubmissao()}
				);
				dao.updateFields(PropostaPrograma.class, proposta.getId(), 
						new String[]{"areaConhecimento", "areaAvaliacao"}, 
						new Object[]{proposta.getAreaConhecimentoSubmissao(), proposta.getAreaAvaliacaoSubmissao()}
				);
			}else{
				if(!ValidatorUtil.isEmpty(proposta.getAreaConhecimentoSubmissao()))
					dao.updateFields(PropostaPrograma.class, proposta.getId(), 
						new String[]{"areaConhecimentoSubmissao", "areaConhecimento"}, 
						new Object[]{proposta.getAreaConhecimentoSubmissao(),proposta.getAreaConhecimentoSubmissao()});
				
				if(!ValidatorUtil.isEmpty(proposta.getAreaAvaliacaoSubmissao()))
					dao.updateFields(PropostaPrograma.class, proposta.getId(), 
							new String[]{"areaAvaliacaoSubmissao", "areaAvaliacao"}, 
							new Object[]{proposta.getAreaAvaliacaoSubmissao(),proposta.getAreaAvaliacaoSubmissao()});
			}
		}
		
		if(!ValidatorUtil.isEmpty(proposta.getNomePrograma())){
			dao.updateField(PropostaPrograma.class, proposta.getId(), "nomePrograma", proposta.getNomePrograma());
		}
		dao.updateField(PropostaPrograma.class, proposta.getId(), "anoInicioGraduacao", 
			ValidatorUtil.isEmpty(proposta.getAnoInicioGraduacao()) ? 0 : proposta.getAnoInicioGraduacao());
		
		/* Remove os cursos. */
		if(!ValidatorUtil.isEmpty(proposta.getPropostasCursoRemovidos())){
			for(PropostaCurso curso : proposta.getPropostasCursoRemovidos()){
				
				/* Remove as associações de programa. */
				List<AssociacaoCurso> associacoes = getGenericDao().findByField(AssociacaoCurso.class, "propostaCurso.id", curso.getId());
				for(AssociacaoCurso associacao : associacoes){
					if(associacao.getId() > 0)
						remove(associacao);
				}
				
				/* Remove as associações com as áreas de concentração. */
				for(PropostaAreaConcCurso areaCurso : curso.getAreasCurso()){
					if(areaCurso.getId() > 0)
						remove(areaCurso);
				}
				
				if(curso.getId() > 0){
					remove(curso);
					proposta.getPropostasCurso().remove(curso);
				}
			}
			proposta.setPropostasCursoRemovidos(new ArrayList<PropostaCurso>());
		}
		
		for(PropostaCurso p : proposta.getPropostasCurso()){
			
			p.setPropostaPrograma(proposta);
			if(p.getTipoHistorico() == TipoHistoricoCurso.DESMEMBRAMENTO_CURSO || p.getTipoHistorico() == TipoHistoricoCurso.FUSAO_CURSO){
				p.setSituacao(PropostaCurso.SITUACAO_EM_FUNCIONAMENTO);
			}else{//Se for Nova Proposta ou Representação Proposta
				p.setSituacao(PropostaCurso.SITUACAO_PROJETO);
			}
			
			if(ValidatorUtil.isEmpty(p.getTipoRegime()))
				p.setTipoRegime(null);
			
			saveOrUpdate(p);
			
			if(!ValidatorUtil.isEmpty(p.getAssociacoesCursoRemovidas())){
				for(AssociacaoCurso associacao : p.getAssociacoesCursoRemovidas()){
					if(associacao.getId()>0){
						remove(associacao);
						if(!ValidatorUtil.isEmpty(p.getAssociacoesCurso()))
							p.getAssociacoesCurso().remove(associacao);
					}
				}
			}
			
			if(!ValidatorUtil.isEmpty(p.getAssociacoesCurso())){
				for(AssociacaoCurso associacao : p.getAssociacoesCurso()){
					associacao.setPropostaCurso(p);
					saveOrUpdate(associacao);
				}
			}
		}
		
		if (!proposta.isEnsinoDistancia()){
			List<PropostaPolo> polosCadastrados = getDao(PropostaPoloDao.class).findByProposta(proposta);
			if (ValidatorUtil.isNotEmpty(polosCadastrados)) {
				getGenericDao().clearSession();
				remove(polosCadastrados);
			}
		}
	}
	
	/**
	 * Responsável por validar os dados das propostas de cursos
	 * 
	 * @throws NegocioException
	 * @throws DAOException 
	 */
	private void validate(PropostaPrograma proposta) throws NegocioException, DAOException{
		
		if (ValidatorUtil.isEmpty(proposta))
			throw new NegocioException("Proposta de Programa não informada.");
		
		if(ValidatorUtil.isEmpty(proposta.getPrograma())){
			if (ValidatorUtil.isEmpty(proposta.getNomePrograma()))
				throw new NegocioException("Nome do programa não informado.");
			else {
				if(StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Mestrado")
						||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Doutorado")
						||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Programa")
						||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Pós-Graduação")
						||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Curso de")
						||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Programa de")
						||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Profissional")
						||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Acadêmico")
						||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Profissionalizante")
						||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Doutorado acadêmico em")
						||StringUtil.containsIgnoreCase(proposta.getNomePrograma(), "Mestrado acadêmico em") ){
					throw new NegocioException("Não são permitidas propostas que contenham como parte do nome as seguintes palavras: "
							+ "'Mestrado', 'Doutorado', 'Programa', 'Pós-Graduação', 'Curso de', 'Programa de', 'Profissional', 'Acadêmico'" 
							+ "'Profissionalizante', 'Doutorado acadêmico em', 'Mestrado acadêmico em'.");
							
				}
			}
			if(ValidatorUtil.isNotEmpty(proposta.getAreaConhecimentoSubmissao()) && proposta.getAreaConhecimentoSubmissao().isInterdisciplinar())
				throw new NegocioException("Não é possível selecionar a área INTERDISCIPLINAR para ser associada a proposta, por favor escolha uma câmara interna desta área.");
		}
		
		ListaMensagens erros = new ListaMensagens();
		
		PropostaProgramaHelper.validaAreasBloqueadasSubmissaoAPCN(proposta.getAreaAvaliacaoSubmissao(), erros);
		if(!erros.isEmpty())
			throw new NegocioException(erros);
		
		if(ValidatorUtil.isNotEmpty(proposta.getPrograma()) && ValidatorUtil.isNotEmpty(proposta.getNomePrograma()))
			throw new NegocioException("Propostas que representem um novo curso em um programa existente deverão utilizar o nome do programa como nome da proposta.");
		
		PropostaInstituicaoEnsino propostaIes = daoPropostaIes.findPrincipalByProposta(proposta.getId());
		
		if (ValidatorUtil.isEmpty(proposta.getModalidadeEnsino()))
			throw new NegocioException("É necessário escolher uma modalidade de ensino.");
		else {
			if (proposta.isEnsinoDistancia() && ValidatorUtil.isNotEmpty(proposta.getAreaAvaliacaoSubmissao())){
				if ((ValidatorUtil.isEmpty(propostaIes.getInstituicao().getNrFaixaIgc()) || propostaIes.getInstituicao().getNrFaixaIgc() < 4))
					throw new NegocioException("Para um programa de educação a distância, é necessário que a instituição de ensino principal tenha IGC superior ou igual a 4.");
			}
		}
		
		if (ValidatorUtil.isNotEmpty(proposta.getPropostasCurso())){
			
			Map<PropostaCurso, GrauAcademico> cursoGrau = new HashMap<PropostaCurso, GrauAcademico>();
			Map<PropostaCurso, List<Curso>> cursosAssociacao = new HashMap<PropostaCurso, List<Curso>>();
			
			HashSet<GrauAcademico> grausCursosExistentes = new HashSet<GrauAcademico>();
			if(ValidatorUtil.isNotEmpty(proposta.getPrograma())){
				List<Curso> listaCursosExistentes = getDao(CursoDao.class).findGeralProjetado(proposta.getPrograma().getId());
				for(Curso cursoPrograma : listaCursosExistentes) {
					if(!cursoPrograma.getSituacaoCurso().getTipoSituacao().isDesativado() && !cursoPrograma.getSituacaoCurso().getTipoSituacao().isEmDesativacao())
						grausCursosExistentes.add(cursoPrograma.getGrauAcademico());
				}
			}
			
			for (PropostaCurso propostaCurso : proposta.getPropostasCurso()){
				
				if (ValidatorUtil.isEmpty(propostaCurso.getGrauAcademico())
						|| ValidatorUtil.isEmpty(propostaCurso.getTipoHistorico())){
					throw new NegocioException("Dados obrigatórios não preenchidos.");
				} else {
					
					if(ValidatorUtil.isNotEmpty(propostaCurso.getSituacao()) && propostaCurso.isEmFuncionamento() && ValidatorUtil.isEmpty(propostaCurso.getInicioFuncionamento()))
						throw new NegocioException("Dados obrigatórios não preenchidos.");
					
					if (cursoGrau.values().contains(propostaCurso.getGrauAcademico())){
						throw new NegocioException("Não é possível inserir dois cursos de mesmo grau acadêmico.");
					}
					
					for (GrauAcademico grau : cursoGrau.values()){
						if((grau.isGrauModalidadeAcademica() && propostaCurso.getGrauAcademico().isGrauModalidadeProfissional()) 
								|| (grau.isGrauModalidadeProfissional() && propostaCurso.getGrauAcademico().isGrauModalidadeAcademica())){
							throw new NegocioException("Não é possível inserir este curso de grau acadêmico " + propostaCurso.getGrauAcademico().getDenominacao() + 
									" pois já foi inserido um curso do grau " + grau.getDenominacao() + ".");
						}
					}
					
					cursoGrau.put(propostaCurso, propostaCurso.getGrauAcademico());
					
					TipoHistoricoCurso tpHistorico = new TipoHistoricoCurso(propostaCurso.getTipoHistorico());
					if (tpHistorico.isDesmembramentoCurso() || tpHistorico.isFusaoCurso()){
						
						if (tpHistorico.isFusaoCurso()){
							if (ValidatorUtil.isEmpty(propostaCurso.getAssociacoesCurso()) || propostaCurso.getAssociacoesCurso().size() < 2)
								throw new NegocioException("É necessário associar ao menos dois programas (da mesma Instituição) para criar uma proposta de 'Fusão de Curso existente'.");
						} else if (tpHistorico.isDesmembramentoCurso()) {
							if (ValidatorUtil.isEmpty(propostaCurso.getAssociacoesCurso()))
								throw new NegocioException("Para criar uma proposta de 'Desmembramento de Curso existente' indique 1 programa.");
							else if (propostaCurso.getAssociacoesCurso().size() > 1)
								throw new NegocioException("Para criar uma proposta de 'Desmembramento de Curso existente' indique apenas 1 programa.");
						}
						
						if (!cursosAssociacao.containsKey(propostaCurso))
							cursosAssociacao.put(propostaCurso, new ArrayList<Curso>());
						
						for (AssociacaoCurso associacao : propostaCurso.getAssociacoesCurso()){
							
							if (ValidatorUtil.isEmpty(associacao.getCurso()))
								throw new NegocioException("O(s) curso(s) associado(s) a proposta no nível "+propostaCurso.getGrauAcademico().getDenominacao()+" não foram identificados.");
							
							if (cursosAssociacao.get(propostaCurso).contains(associacao.getCurso()))
								throw new NegocioException("O desmembramento ou fusão já foi associada ao curso informado.");
							
							cursosAssociacao.get(propostaCurso).add(associacao.getCurso());
						}

					}
					
					if(grausCursosExistentes.contains(propostaCurso.getGrauAcademico())){
						throw new NegocioException("Já existe um curso associado ao programa com o nível informado.");
					}else{
						if(propostaCurso.getGrauAcademico().isGrauModalidadeAcademica()){
							if(grausCursosExistentes.contains(new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL)) 
									|| grausCursosExistentes.contains(new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL))){
								throw new NegocioException("Não podem existir cursos de modalidade Profissional e Acadêmico relacionados ao mesmo programa.");
							}
						}else if(propostaCurso.getGrauAcademico().isGrauModalidadeProfissional()){
							if(grausCursosExistentes.contains(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO))
									|| grausCursosExistentes.contains(new GrauAcademico(GrauAcademico.DOUTORADO))){
								throw new NegocioException("Não podem existir cursos de modalidade Acadêmico e Profissional relacionados ao mesmo programa.");
							}
						}
					}
					
					if (ValidatorUtil.isEmpty(proposta.getPropostasCursoRemovidos()) && proposta.isEnsinoDistancia() && !propostaCurso.getGrauAcademico().isMestradoAcademicoOrProfissional())
						throw new NegocioException("Para a modalidade de educação a distância só é possível adicionar curso de mestrado.");
				}
			}
			
			if (ValidatorUtil.isNotEmpty(cursosAssociacao)){
				
				List<Long> ids = new ArrayList<>();
				for(List<Curso> c : cursosAssociacao.values()) {
					for(Curso curso : c) {
						ids.add(curso.getId());
					}
				}
				
				List<Curso> cursos = daoCurso.findById(ids);
				for (PropostaCurso propostaCurso : proposta.getPropostasCurso()){
					
					for (AssociacaoCurso associacao : propostaCurso.getAssociacoesCurso()){
						if (cursos.contains(associacao.getCurso())){
							Curso c = cursos.get(cursos.indexOf(associacao.getCurso()));
							if (!c.getGrauAcademico().equals(propostaCurso.getGrauAcademico())){
								TipoHistoricoCurso tpHistorico = new TipoHistoricoCurso(propostaCurso.getTipoHistorico());
								if (tpHistorico.isDesmembramentoCurso()){
									throw new NegocioException("Para criar uma proposta de curso novo, é necessário clicar em 'Inserir Curso' " +
											"antes de adicionar o 2º nível do programa selecionado.");
								} else if (tpHistorico.isFusaoCurso()){
									throw new NegocioException("Para criar uma proposta de curso novo a partir da 'Fusão de Curso existente', " +
											"a proposta deverá ter o(s) mesmo(s) nível(is) e a(s) mesma(s) modalidade(s) dos programas selecionados.");
								}
							}
						} else {
							throw new NegocioException("O(s) curso(s) associado(s) a proposta no nível "+propostaCurso.getGrauAcademico().getDenominacao()+" não foram identificados.");
						}
					}
					
				}
				
				Map<Curso,ProgramaInstituicaoEnsino> mapaCursoIes = daoProgramaIes.findByCursos(ids);
				for(ProgramaInstituicaoEnsino programaIes : mapaCursoIes.values()){
					if (!programaIes.getInstituicaoEnsino().equals(propostaIes.getInstituicao()))
						throw new NegocioException("Não é possível inserir um programa que não pertença à Instituição de ensino da proposta.");
				}
			}
		}
	}
	
}