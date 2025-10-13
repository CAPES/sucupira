package br.gov.capes.sucupira.pcn.helper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.helper.AbstractSucupiraHelper;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo_pre.dao.CorreioEletronicoPreDao;
import br.gov.capes.corporativo_pre.dao.IdentificadorRegistradoPreDao;
import br.gov.capes.corporativo_pre.dao.NomeAbntPreDao;
import br.gov.capes.corporativo_pre.dao.TituloPessoaFisicaPreDao;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.corporativo_pre.dominio.TituloPessoaFisicaPre;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.ReconsideracaoDocumento;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.pcn.dao.PropostaConteudoMetadadoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaDisciplinaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaDocenteDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProducaoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProjetoPesquisaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaQuantProducaoDocenteDao;
import br.gov.capes.sucupira.pcn.dominio.AssociacaoCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCaracterizacao;
import br.gov.capes.sucupira.pcn.dominio.PropostaConteudoMetadado;
import br.gov.capes.sucupira.pcn.dominio.PropostaContextualizacao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocumento;
import br.gov.capes.sucupira.pcn.dominio.PropostaIesTelefone;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaLinhaPesquisa;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaQuantProducaoDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoHistoricoCurso;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

@Named
public class PropostaProgramaHelper extends AbstractSucupiraHelper{

	/** Tipo de situação da proposta permitidos para cancelamento da proposta de programa. */
	public static List<Long> idsSitPropostasConsideradosParaCancelamento = new ArrayList<Long>(Arrays.asList(
																				TipoSituacaoProposta.HOMOLOGADA_PRO_REITOR,
																				TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA,
																				TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO,
																				TipoSituacaoProposta.EM_DILIGENCIA_TECNICA,
																				TipoSituacaoProposta.VALIDADO_TECNICAMENTE,
																				TipoSituacaoProposta.VALIDADO_TECNICAMENTE_PENDENCIAS,
																				TipoSituacaoProposta.EM_DILIGENCIA_PROGRAMA,
																				TipoSituacaoProposta.RETORNADA_PRO_REITORIA,
																				TipoSituacaoProposta.PENDENTE_ANALISE_MERITO,
																				TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO,
																				TipoSituacaoProposta.PENDENTE_ANALISE_CTC,
																				TipoSituacaoProposta.MUDANCA_AREA_AVALIACAO,
																				TipoSituacaoProposta.PENDENTE_CHANCELA_COORD_AREA_ENQUADRAMENTO,
																				TipoSituacaoProposta.EM_DILIGENCIA,
																				TipoSituacaoProposta.PENDENTE_ANALISE_MERITO_APOS_DILIGENCIA,
																				TipoSituacaoProposta.ANALISADA_MUDANCA_AREA_AVALIACAO,
																				TipoSituacaoProposta.PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO,
																				TipoSituacaoProposta.ANALISE_AREA_ESTORNADA,
																				TipoSituacaoProposta.ESTORNADA_ANALISE_TECNICA,
																				TipoSituacaoProposta.ANALISE_RECONSIDERACAO_ESTORNADA,
																				TipoSituacaoProposta.ANALISE_RECONSIDERACAO_CTC_ESTORNADA,
																				TipoSituacaoProposta.ANALISE_CTC_ESTORNADA,
																				TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA,
																				TipoSituacaoProposta.EM_ANALISE_MERITO));
	
	@Inject
	private PropostaProgramaDao propostaDao;
	
	/** Constante que indica o conceito mínimo de um programa para que seja associada uma proposta de doutorado */
	private static final long CONCEITO_MINIMO_PROGRAMA =  3;

	public static boolean isSituacaoPermitidaCancelamento(long idTipoSituacao){
		return idsSitPropostasConsideradosParaCancelamento.contains(idTipoSituacao);
	}
	
	public PropostaPrograma recuperarDadosProposta(Long idProposta) throws DAOException{
		
		PropostaPrograma proposta = propostaDao.findProjetadoByPrimaryKey(idProposta);
		proposta.inicializaListas();
		
		/* Carrega os dados dos cursos. */
		proposta.setPropostasCurso(propostaDao.findPropostasCurso(proposta.getId()));
		for(PropostaCurso curso : proposta.getPropostasCurso()){
			curso.setTipo(new TipoHistoricoCurso(curso.getTipoHistorico()));
			if(curso.getTipo().isDesmembramentoCurso() || curso.getTipo().isFusaoCurso())
				curso.setAssociacoesCurso(genericDao.findByField(AssociacaoCurso.class, "propostaCurso.id", curso.getId()));
		}
		
		/* Carrega os dados das instituições de ensino. */
		recuperaDadosInstituicoes(proposta);
		
		proposta.setCaracterizacao(genericDao.findUniqueByField(PropostaCaracterizacao.class, "proposta.id", proposta.getId()));
		
		proposta.setContextualizacao(genericDao.findUniqueByField(PropostaContextualizacao.class, "proposta.id", proposta.getId()));

		/* Carrega os dados das áreas de concentração. */
		proposta.setAreas(genericDao.findByField(PropostaAreaConcentracao.class, "propostaPrograma.id", proposta.getId()));

		/* Carrega os dados das linhas de pesquisas. */
		proposta.setLinhas(genericDao.findByField(PropostaLinhaPesquisa.class, "propostaPrograma.id", proposta.getId()));

		/* Carrega os dados das disciplinas. */
		proposta.setDisciplinas(getDao(PropostaDisciplinaDao.class).findByProposta(proposta.getId()));

		/* Carrega os dados dos docentes. */
		recuperaDadosDocentes(proposta);

		/* Carrega os dados dos projetos de pesquisa. */
		proposta.setProjetos(getDao(PropostaProjetoPesquisaDao.class).findByProposta(proposta.getId()));

		/* Carrega os dados dos vínculos entre os docentes e disciplinas. */
		proposta.setDocentesDisciplinas(genericDao.findByField(PropostaDocenteDisciplina.class, "propostaDocente.propostaPrograma.id", proposta.getId()));

		/* Carrega os dados das produções intelectuais. */
		proposta.setProducoes(getDao(PropostaProducaoDao.class).findProducoesProjetadoByProposta(proposta.getId()));

		proposta.setHistorico(genericDao.findByField(PropostaSituacao.class, "proposta.id", proposta.getId(), "dataCadastro", "DESC"));

		proposta.setConteudoMetadados(genericDao.findByField(PropostaConteudoMetadado.class, "proposta.id", proposta.getId(), "conteudo.detalhe.nrOrdemApresentacao", "ASC"));
		
		Map<MetadadosPrograma, List<PropostaConteudoMetadado>> metadadosProposta = new HashMap<MetadadosPrograma, List<PropostaConteudoMetadado>>();

		List<MetadadosPrograma> meta = new ArrayList<MetadadosPrograma>();
		
		FormularioMetadadoPrograma formulario = getDao(FormularioMetadadoProgramaDao.class).findProjetadoCursosNovos();
		if(formulario != null && formulario.getMetadados() != null)
			meta = formulario.getMetadados();

		for (MetadadosPrograma m : meta){

			List<PropostaConteudoMetadado> conteudo = getDao(PropostaConteudoMetadadoDao.class).findByPropostaMetadado(proposta.getId(), m.getId());
			if (conteudo != null && !conteudo.isEmpty()){
				if (!metadadosProposta.containsKey(m))
					metadadosProposta.put(m, new ArrayList<PropostaConteudoMetadado>());
				metadadosProposta.get(m).addAll(conteudo);
			}

		}
		
		proposta.setMapaMetadados(metadadosProposta);
		
		carregarDocumentos(proposta);

		Reconsideracao rec = getDao(ReconsideracaoDao.class).findReconsideracao(proposta);
		if (ValidatorUtil.isNotEmpty(rec)){
			rec.setDocumentos(genericDao.findByField(ReconsideracaoDocumento.class, "reconsideracao.id", rec.getId()));
			proposta.setReconsideracao(rec);
		}

		return proposta;
		
	}

	public void recuperaDadosInstituicoes(PropostaPrograma proposta) {
		
		proposta.setInstituicoes(genericDao.findByField(PropostaInstituicaoEnsino.class, "proposta.id", proposta.getId()));
		List<Long> idsIes = SucupiraUtil.getIdsObjetos(proposta.getInstituicoes(),"instituicao.id");
		
		Map<Long, EnderecoFisico> enderecos = getDao(EnderecoFisicoDao.class).findMapEnderecoFisicoPrincipalByPessoaIES(idsIes,TipoFinalidadeEndereco.CONTATO);
		Map<Long, String> emails = getDao(CorreioEletronicoDao.class).emailPrincipalContato(idsIes, TipoFinalidadeEndereco.CONTATO);
		Map<Long, Telefone> telefones = getDao(TelefoneDao.class).findTelefonesByPessoaJuridicas(idsIes, false, TipoFinalidadeEndereco.CONTATO);
		Map<Long, Telefone> faxes = getDao(TelefoneDao.class).findTelefonesByPessoaJuridicas(idsIes, true);
		Map<Long, String> urls = getDao(EnderecoURLDao.class).findAllPrincipalByPessoa(idsIes, TipoFinalidadeEndereco.CONTATO, true);
		
		for(PropostaInstituicaoEnsino p : proposta.getInstituicoes()){
			if (enderecos.containsKey(p.getInstituicao().getId())){
				p.getInstituicao().setEnderecoFisico(enderecos.get(p.getInstituicao().getId()));
				p.setEndereco(enderecos.get(p.getInstituicao().getId()));
			}
			if (emails.containsKey(p.getInstituicao().getId()))
				p.setEmail(new CorreioEletronico(emails.get(p.getInstituicao().getId())));
			if (telefones.containsKey(p.getInstituicao().getId())){
				p.setTelefoneIes(new PropostaIesTelefone());
				p.getTelefoneIes().setTelefone(telefones.get(p.getInstituicao().getId()));
			}
			if (faxes.containsKey(p.getInstituicao().getId())){
				p.setFaxIes(new PropostaIesTelefone());
				p.getFaxIes().setTelefone(faxes.get(p.getInstituicao().getId()));
			}
			if (urls.containsKey(p.getInstituicao().getId())) {
				EnderecoURL url = new EnderecoURL();
				url.setDsUrl(urls.get(p.getInstituicao().getId()));
				p.setUrl(url);
			}
		   if(p.isPrincipal()){
				proposta.setIntituicaoEnsino(p);
				proposta.getIntituicaoEnsino().setProReitor(getDao(ProReitorDao.class).findByIes(p.getInstituicao().getId()));
			}
		    
		}
	}
	
	/**
	 * Responsável por recuperar alguns dados pessoais dos docentes
	 * 
	 * @param proposta 
	 * @return
	 */
	public void recuperaDadosDocentes(PropostaPrograma proposta){
		proposta.setDocentes(getDao(PropostaDocenteDao.class).findDocentesByPropostaPrograma(proposta.getId()));
		
		if(!ValidatorUtil.isEmpty(proposta.getDocentes())){
			List<Long> idsPessoa = SucupiraUtil.getIdsObjetos(proposta.getDocentes(),"pessoa.id");
			List<Long> idsDocente = SucupiraUtil.getIdsObjetos(proposta.getDocentes());

			Map<Long, List<PropostaQuantProducaoDocente>> mapaPropostaQuant =  getDao(PropostaQuantProducaoDocenteDao.class).findMapaAllByDocente(idsDocente);
			Map<Long, TituloPessoaFisicaPre> mapaTitulo = getDao(TituloPessoaFisicaPreDao.class).findMapaTituloMaisRecenteByPessoa(idsPessoa);
			Map<Long, CorreioEletronicoPre> mapaEmail = getDao(CorreioEletronicoPreDao.class).findMapaCorreioEletronicoByPessoa(idsPessoa);			
			Map<Long, IdentificadorRegistradoPre> identificadores = getDao(IdentificadorRegistradoPreDao.class).findUltimoIdentificadorByPessoas(idsPessoa);
			Map<Long, List<NomeAbntPre>> abreviaturas = getDao(NomeAbntPreDao.class).findAbreviaturasByPessoas(idsPessoa);

			for(PropostaDocente d : proposta.getDocentes()){
				d.getPessoa().setTituloPessoaFisica(mapaTitulo.get(d.getPessoa().getId()));
				d.getPessoa().setCorreioEletronico(mapaEmail.get(d.getPessoa().getId()));
				d.getPessoa().setIdentificador(identificadores.get(d.getPessoa().getId()));
				d.getPessoa().setNomesAbreviados(abreviaturas.get(d.getPessoa().getId()));
				d.setProducoesComplementares(mapaPropostaQuant.get(d.getId()));
			}

		}
	}
	
	/**
	 * Carrega os documentos associados à proposta
	 * 
	 * @param proposta
	 * @throws DAOException
	 */
	private void carregarDocumentos(PropostaPrograma proposta) throws DAOException {
		/* Carrega os documentos associados à proposta. */
		proposta.setDocumentos(genericDao.findByField(PropostaDocumento.class, "proposta.id", proposta.getId()));
		proposta.setArquivoAnalise(new Arquivo(propostaDao.findIdDocumentoAnaliseByProposta(proposta.getId())));
	}
	
	/**
	 * Método que bloqueia retorna uma lista com um erro negocial caso o grau do programa seja Mestrado e o conceito seja 3.
	 * @param idPrograma
	 * @return
	 */
	public static void validaGrauAcademicoEConceitoPrograma(long idPrograma, ListaMensagemNegocio erros){
		if(possuiApenasMestrado(idPrograma)){
			String conceito = getDao(ProgramaDao.class).findConceitoByPrograma(idPrograma);
			
			String regexApenasNumeros = "[0-9]+";
			
			if(conceito != null && conceito.matches(regexApenasNumeros)){
				if(Long.parseLong(conceito) <= CONCEITO_MINIMO_PROGRAMA)
					erros.addErro("Para criar uma proposta de curso novo associada ao programa com curso de mestrado existente, o conceito deste programa deverá ser maior que " + CONCEITO_MINIMO_PROGRAMA + ".");
			}
		}
	}
	
	
	public static void validaAreasBloqueadasSubmissaoAPCN(AreaAvaliacao area, ListaMensagens erros) throws DAOException{
		if(!ValidatorUtil.isEmpty(area)){
			Long[] idsAreas = ParametroAvaliacaoHelper.getInstance().getParametroLongArray(ParametrosGeraisAvaliacao.IDS_AREAS_AVALIACAO_BLOQUEADAS_APCN);
			if(!ValidatorUtil.isEmpty(idsAreas)){
				if( Arrays.asList(idsAreas).contains((long)area.getId())){
					erros.addErro("Não será permitida a escolha da área de avaliação '"+area.getCodigoNome()+"' para a submissão de proposta de curso novo.");
				}
			}
		}
	}
	
	
	/**
	 * Método que verifica se o programa passado como parâmetro possui apenas um curso, sendo que esse único curso deve ser de Mestrado
	 * @param idPrograma
	 * @return
	 */
	private static boolean possuiApenasMestrado(long idPrograma){
		List<Curso> cursos = getDao(CursoDao.class).findByPrograma(idPrograma);
		
		if(ValidatorUtil.isNotEmpty(cursos)){
			if(cursos.size() == 1){
				if(cursos.get(0).getGrauAcademico().isMestradoAcademicoOrProfissional()){
					return true;
				}
			}
		}
		
		return false;
	}
	
	
}
