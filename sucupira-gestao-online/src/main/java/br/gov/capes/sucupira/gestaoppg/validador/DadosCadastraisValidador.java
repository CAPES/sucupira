package br.gov.capes.sucupira.gestaoppg.validador;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.TipoAreaConhecimento;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

@Named
public class DadosCadastraisValidador {
	
	@Inject
	private AreaConcentracaoProgramaDao areaConcentracaoDao;
	
	@Inject
	private LinhaPesquisaDao linhaPesquisaDao;
	
	@Inject
	private ProgramaInstituicaoEnsinoDao programaIesDao;
	
	@Inject
	private CursoDao cursoDao;
	
	public DadosCadastraisValidador() {
		super();
	}
	
	public DadosCadastraisValidador(AreaConcentracaoProgramaDao areaConcentracaoDao, LinhaPesquisaDao linhaPesquisaDao,
			ProgramaInstituicaoEnsinoDao programaIesDao, CursoDao cursoDao) {
		super();
		this.areaConcentracaoDao = areaConcentracaoDao;
		this.linhaPesquisaDao = linhaPesquisaDao;
		this.programaIesDao = programaIesDao;
		this.cursoDao = cursoDao;
	}



	public void validaDadosObrigatorios(Programa obj, boolean isPerfilDAV) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		ListaMensagens listaErro = new ListaMensagens();
		
		
		if(ValidatorUtil.isEmpty(obj.getNome()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome");
		
		if(ValidatorUtil.isEmpty(obj.getAreaConhecimento()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Área Básica");
		
		if(ValidatorUtil.isEmpty(obj.getAreaConhecimento().getAreaAvaliacao()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Área de Avaliação");
		
		if(ValidatorUtil.isEmpty(obj.getHistoricoTipoRegimeLetivo()))
			lista.addErro("É necessário que o programa possua pelo menos um tipo de regime letivo.");
		
		if(ValidatorUtil.isEmpty(obj.getModalidade()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Modalidade");
	
		if (!isPerfilDAV) {
			if(ValidatorUtil.isEmpty(obj.getNomeIngles()))
				lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome em Inglês");
		}
		
		if(!ValidatorUtil.validateMaxCaracteres(obj.getObservacoes(), 4000, "Observações", null))
			lista.addErro(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Observações", 4000);

		validateListaAreaConcentracaoPrograma(obj, lista);
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	public void validaDadosObrigatoriosProgramaInstituicaoEnsino(ProgramaInstituicaoEnsino obj) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(obj.getInstituicaoEnsino()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Instituição de Ensino Superior");
		
		if(ValidatorUtil.isEmpty(obj.getEnderecoFisico().getNrCep()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "CEP");

		if(ValidatorUtil.isNotEmpty(obj.getEnderecoFisico().getNrCep())){
			if(obj.getEnderecoFisico().getNrCep().length() < 8){
				lista.addErro("O número do CEP informado está inválido. Favor digite um CEP válido.");
			}
		}
		
		if(ValidatorUtil.isEmpty(obj.getEnderecoFisico().getDsLogradouro()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Logradouro");
		
		if(ValidatorUtil.isEmpty(obj.getEnderecoFisico().getDsNumeroEndereco()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Número");
		
		if(ValidatorUtil.isEmpty(obj.getEnderecoFisico().getNmBairro()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Bairro");
		
		if(ValidatorUtil.isEmpty(obj.getEnderecoFisico().getMunicipio()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Município");
		
		if(ValidatorUtil.isEmpty(obj.getEnderecoFisico().getMunicipio().getUf()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "UF");
		
		
		if(ValidatorUtil.isNotEmpty(obj.getEnderecoFisico().getDsComplemento())){
			if(!ValidatorUtil.validateMaxCaracteres(obj.getEnderecoFisico().getDsComplemento(), 300, "Complemento", null))
				lista.addErro(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Complemento", 300);
		}
		
		ListaMensagens listaErro = new ListaMensagens();
		if(ValidatorUtil.isNotEmpty(obj.getCorreioEletronico().getDsCorreioEletronico()) && !ValidatorUtil.validateEmail(obj.getCorreioEletronico().getDsCorreioEletronico(), listaErro ))
			lista.addErro(MensagensArquitetura.EMAIL_INVALIDO, "E-mail Institucional do Programa");
		
		if(ValidatorUtil.isEmpty(obj.getCorreioEletronico().getDsCorreioEletronico()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "E-mail Institucional do Programa");
		
		if(!ValidatorUtil.validateUrl(obj.getEnderecoURL().getDsUrl(), null))
			lista.addErro(MensagensArquitetura.URL_INVALIDA, "URL");
		
		if(ValidatorUtil.isEmpty(obj.getNrLatitude()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Latitude");
		
		if(ValidatorUtil.isEmpty(obj.getNrLongitude()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Longitude");

		if(!ValidatorUtil.validateRequiredData(obj.getPeriodos(), "Data de Início da Associação", null))
			lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data de Início da Associação");

		if(ValidatorUtil.isNotEmpty(obj.getFax().getTelefone().getCdArea()) ^ ValidatorUtil.isNotEmpty(obj.getFax().getTelefone().getNrTelefone())){
			lista.addErro("O campo fax foi preenchido incorretamente.");
		}
		
		if(ValidatorUtil.isNotEmpty(obj.getFax().getTelefone().getNrTelefone()) && obj.getFax().getTelefone().getNrTelefone().length() < 8){
			lista.addErro("O campo fax deve ter pelo menos 8 números");
		}

		if(ValidatorUtil.isNotEmpty(obj.getDiscentes()) && ValidatorUtil.isNotEmpty(obj.getPeriodos()) ){
			int countMatriculados = 0;
			for(Discente discente: obj.getDiscentes()){
				if(discente.getSituacao().getDenominacao().equalsIgnoreCase("MATRICULADO")){
					countMatriculados++;
				}
			}
			for(ProgramaIesPeriodo periodo: obj.getPeriodos()){
				if(periodo.getDataExclusao() != null && countMatriculados > 0) {
					lista.addErro("Não é possível terminar a vigência da IES, pois há discentes ativos");
				}
				if(periodo.getDataExclusao() != null && obj.getPrincipal()){
					lista.addErro("Não é possível terminar a vigência da IES porque ela é a IES principal da rede");

				}
			}
		}

		if(ValidatorUtil.isEmpty(obj.getProgramaInstituicaoEnsinoTelefone()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Dados Telefônicos");

		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	public void validaDadosObrigatoriosCurso(Curso obj) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(obj.getNome()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome");
		
		if(ValidatorUtil.isNotEmpty(obj.getNome())) {
			if(!ValidatorUtil.validateMaxCaracteres(obj.getNome(), 255, "Nome", null))
				lista.addErro(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Nome", 255);
		}
		
		if(ValidatorUtil.isEmpty(obj.getGrauAcademico()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nível");
		
		if(ValidatorUtil.isEmpty(obj.getSituacaoCurso().getTipoSituacao()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Situação");
		
		if(!ValidatorUtil.validateNumeroNatural(obj.getCreditosDisciplinas(), "Créditos em Disciplinas para Titulação", null))
			lista.addErro(MensagensArquitetura.NUMERO_NATURAL_INVALIDO, "Créditos em Disciplinas para Titulação");
		
		if(!ValidatorUtil.validateNumeroNatural(obj.getCreditosTrabConclusao(), "Créditos em Trabalhos de Conclusão para Titulação", null))
			lista.addErro(MensagensArquitetura.NUMERO_NATURAL_INVALIDO, "Créditos em Trabalhos de Conclusão para Titulação");
		
		if(!ValidatorUtil.validateNumeroNatural(obj.getCreditosOutros(), "Outros Créditos para Titulação", null))
			lista.addErro(MensagensArquitetura.NUMERO_NATURAL_INVALIDO, "Outros Créditos para Titulação");
		
		if(!ValidatorUtil.validateNumeroNatural(obj.getEquivalenciaCreditoCargaHoraria(), "Equivalência Hora-Aula/Crédito", null))
			lista.addErro(MensagensArquitetura.NUMERO_NATURAL_INVALIDO, "Equivalência Hora-Aula/Crédito");
			
		if(obj.getObservacoes() != null){
			if(!ValidatorUtil.validateMaxCaracteres(obj.getObservacoes(), 4000, "Observações", null))
				lista.addErro(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Observações", 255);
		}
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	public void validaCadastroCurso(Curso curso) throws NegocioException{
		
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		Programa programa = curso.getPrograma();
		
		int totalCursosNaoDesativados = 0;
		List<Curso> listaCurso = cursoDao.findGeralProjetado(programa.getId());
		HashSet<GrauAcademico> graus = new HashSet<GrauAcademico>();
		
		for(Curso cursoPrograma : listaCurso) {
			if(!cursoPrograma.getSituacaoCurso().getTipoSituacao().isDesativado()) {
				totalCursosNaoDesativados++;
				graus.add(cursoPrograma.getGrauAcademico());
			}
		}
		
		if(curso.getId() == 0){
			
			if(graus.contains(curso.getGrauAcademico())){
				lista.addErro("Já existe um curso associado ao programa com o nível informado.");
			}else{
				if(curso.getGrauAcademico().isGrauModalidadeAcademica()){
					if(graus.contains(new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL)) 
							|| graus.contains(new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL))){
						lista.addErro("Não podem existir cursos de modalidade Profissional e Acadêmico relacionados ao mesmo programa.");
					}
				}else if(curso.getGrauAcademico().isGrauModalidadeProfissional()){
					if(graus.contains(new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO))
							|| graus.contains(new GrauAcademico(GrauAcademico.DOUTORADO))){
						lista.addErro("Não podem existir cursos de modalidade Acadêmico e Profissional relacionados ao mesmo programa.");
					}
				}
			}
			
			if(totalCursosNaoDesativados >= 2){
				lista.addErro("Não é possível adicionar mais de dois cursos com situação diferente de DESATIVADO programa.");
			}
			
		}
		
		if(!ProgramaModalidade.isGrauAcademicoModalidadeOk(curso.getGrauAcademico().getId(), programa.getModalidade().getId())){
			String nomeModalidade = ProgramaModalidade.getNomeById(programa.getModalidade().getId());
			lista.addErro(String.format("O programa possui modalidade %s e o nível do curso também deve ser de carater %s.", nomeModalidade, nomeModalidade));
		}
		
		if(programa.getSituacaoPrograma().getTipoSituacao().isEmProjeto()) {
			if(!curso.getSituacaoCurso().getTipoSituacao().isEmProjeto()){
				lista.addErro("Se o programa está com situação em projeto, os seus respectivos cursos só poderão possuir a situação em projeto.");
			}
		}else if(programa.getSituacaoPrograma().getTipoSituacao().isDesativado()) {
			if(!curso.getSituacaoCurso().getTipoSituacao().isDesativado()){
				lista.addErro("Se o programa está com situação Desativado, os seus respectivos cursos só poderão possuir a situação Desativado.");
			}
		}
		
		if(!lista.isEmpty()){
			throw new NegocioException(lista);
		}
	}
	
	public void validaCadastroProgramaInstituicaoEnsino(ProgramaInstituicaoEnsino programaIes) throws NegocioException {
		if(programaIes==null)
			throw new NegocioException("O Programa Instituição de Ensino não foi preenchido.");
		
		if(ValidatorUtil.isEmpty(programaIes.getInstituicaoEnsino())
			||ValidatorUtil.isEmpty(programaIes.getPeriodos())
			||programaIes.getEnderecoFisico()==null
			||ValidatorUtil.isEmpty(programaIes.getProgramaInstituicaoEnsinoTelefone())){
			
			throw new NegocioException("Dados obrigatórios não foram preenchidos.");
		}
			
		ListaMensagemNegocio lista = new ListaMensagemNegocio();

		//https://redmine.capes.gov.br/issues/72174 - Validação do email para evitar erro.
		if(programaIes.getCorreioEletronico() != null && !ValidatorUtil.validateEmail(programaIes.getCorreioEletronico().getDsCorreioEletronico(), null))
			lista.addErro(MensagensArquitetura.EMAIL_INVALIDO, "E-mail Institucional do Programa");
		
		ProgramaInstituicaoEnsino programaIesFromDB = programaIesDao.findProjetadoByIesPrograma(programaIes.getInstituicaoEnsino().getId(), programaIes.getPrograma().getId());
		if(programaIesFromDB != null && programaIesFromDB.getId() != programaIes.getId()){
			lista.addErro("A instituição de ensino informada já se encontra associada ao programa.");
		}

		List<Pair<Date, Date>> periodosData = getPeriodosPair(programaIes.getPeriodos());
		
		boolean ordemDatasValida = true;
		
		for(Pair<Date, Date> p: periodosData){
			if(p.getSecond() != null){
				ordemDatasValida = CalendarUtil.isOrdemTemporal(p.getFirst(), p.getSecond(), true);
				if(!ordemDatasValida){
					lista.addErro("Existe um ou mais períodos com data fim menor que data início.");
				}
			}
		}
		
		if(CalendarUtil.isConcomitante(periodosData))
			lista.addErro("Existem Períodos Concomitantes de Associação da Instituição de Ensino com o Programa.");
		
		if(!lista.isEmpty()){
			throw new NegocioException(lista);
		}
	}
	
	public void validaCadastro(Programa programa) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(programa == null)
			throw new NegocioException("O programa não foi preenchido.");
		
		if(ValidatorUtil.isEmpty(programa.getCodigo()) 
				|| ValidatorUtil.isEmpty(programa.getCodigoSNPG()) 
				|| ValidatorUtil.isEmpty(programa.getNome())
				|| ValidatorUtil.isEmpty(programa.getAreaConhecimento())
				|| ValidatorUtil.isEmpty(programa.getHistoricoTipoRegimeLetivo())
				|| ValidatorUtil.isEmpty(programa.getModalidade())
				|| ValidatorUtil.isEmpty(programa.getDataCadastro())
				|| programa.getSituacaoPrograma() == null){
			throw new NegocioException("Dados obrigatórios do programa não foram preenchidos.");
		}
		
		if(ValidatorUtil.isNotEmpty(programa.getAreaConhecimento()) && ValidatorUtil.isNotEmpty(programa.getAreaConhecimento().getTipoAreaConhecimento())) {
			if(programa.getAreaConhecimento().getTipoAreaConhecimento().getId() == TipoAreaConhecimento.GRANDE_AREA){
				lista.addErro("Não é permitido selecionar uma Grande área para a área Básica do Programa.");
			}
		}	
		
		if(ValidatorUtil.isEmpty(programa.getHistoricoTipoRegimeLetivo())){
			lista.addErro("É necessário que o programa possua pelo menos um tipo de regime letivo.");
		}else{
			HashSet<Integer> anos = new HashSet<>();
			for(ProgramaTipoRegimeLetivo pt : programa.getHistoricoTipoRegimeLetivo()){
				if(pt.getAnoInicio() > CalendarUtil.getAnoAtual()){
					lista.addErro("O ano de início do tipo de regime letivo deve ser anterior ou igual ao ano atual.");
				}
				if(!anos.add(pt.getAnoInicio())){
					lista.addErro("Não é permitido que haja mais de um tipo de regime letivo com o mesmo ano de início.");
				}
			}
		}
		
		try{
			validateAreas(programa.getAreasConcentracaoPrograma());
		}catch(NegocioException negocio){
			lista.addAll(negocio.getListaMensagens());
		}
	
		if(!lista.isEmpty()){
			throw new NegocioException(lista);
		}
	}
	
	public void validaAbaDadosInstitucionais(Programa obj) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(obj.getProgramasInstituicaoEnsino())){
			lista.addErro("É necessário haver ao menos uma instituição de ensino vinculada ao programa.");
		} else {
			boolean existePrincipal = false;
			for(ProgramaInstituicaoEnsino pies : obj.getProgramasInstituicaoEnsino()){
				if(pies.getPrincipal()){
					existePrincipal = true;
					break;
				}
			}
			if(!existePrincipal){
				lista.addErro("É necessário selecionar uma Intituição de Ensino como principal.");
			}
		}
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
		
	}
	
	public void validaAbaDadosCursos(Programa obj, String ultimaSituacaoDoCursoAlterado) throws NegocioException {
		ListaMensagens lista = new ListaMensagens();
		boolean possuiCursoEmFuncionamento = false;
		boolean possuiCursoEmSuspenso = false;
		
		if(ValidatorUtil.isEmpty(obj.getCursos())){
			lista.addErro("É necessário haver ao menos um curso vinculado ao programa.");
		}
		
		for (Curso curso : obj.getCursos()) {
			
			if(curso.getSituacaoCurso().getTipoSituacao().getId() == TipoSituacao.EM_FUNCIONAMENTO) {
				possuiCursoEmFuncionamento = true;
			}
			if(curso.getSituacaoCurso().getTipoSituacao().getId() == TipoSituacao.SUSPENSAO_TEMPORARIA) {
				possuiCursoEmSuspenso = true;
			}
			
		}
		
		if(possuiCursoEmFuncionamento && possuiCursoEmSuspenso) {
			lista.addErro("Os dois cursos do programa devem estar na situação "+ultimaSituacaoDoCursoAlterado);
		}
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
		
	}
	
	private void validateAreas(Collection<AreaConcentracaoPrograma> areas) throws NegocioException{
		
		if(ValidatorUtil.isEmpty(areas)){
			return;
		}
		
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		boolean existeAreaVigenciaAberta = false;
		
		HashMap<AreaConcentracaoPrograma, List<LinhaPesquisa>> mapaAreaLinha = linhaPesquisaDao.findByAreaConcentracao(SucupiraUtil.getIdsObjetos(areas));
		
		for(AreaConcentracaoPrograma area : areas){
			
			if(ValidatorUtil.isEmpty(area.getNome())){
				lista.addErro("Existe uma ou mais áreas de concentração com o nome vazio.");
			}
			
			if(!ValidatorUtil.validaDate(area.getDataInclusao())){
				lista.addErro("Existe uma ou mais áreas de concentração com a data de início inválida ou vazia.");
			}
			
			if(!CalendarUtil.isOrdemTemporal(area.getDataInclusao(), area.getDataExclusao(), true)){
				lista.addErro("A data de início da área de concentração deve ser posterior ou igual a data de fim.");
			}
			
			if(CalendarUtil.isPosteriorDataAtual(area.getDataInclusao())){
				lista.addErro("A data de início da área de concentração deve ser anterior ou igual a data atual.");
			}
			
			if(area.getDataExclusao() == null){
				existeAreaVigenciaAberta = true;
			}
			
			List<LinhaPesquisa> linhas = mapaAreaLinha.get(area);
			if(ValidatorUtil.isNotEmpty(linhas)){
				for(LinhaPesquisa linha : linhas){
					if(!PeriodoUtil.isInicioFimContidoPeriodo(linha.getDhInicio(), linha.getDhFim(), area.getDataInclusao(), area.getDataExclusao())){
						
						lista.addErro(	String.format("A vigência da linha de pesquisa %s (%s a %s) deve está contida na vigência da área de concentração %s (%s a %s).", 
										linha.getNome(),
										StringUtil.formataData(linha.getDhInicio(), "-"),
										StringUtil.formataData(linha.getDhFim(), "-"),
										area.getNome(), 
										StringUtil.formataData(area.getDataInclusao(), "-"), 
										StringUtil.formataData(area.getDataExclusao(), "-")));
						
					}
				}
			}
			
		}
		
		if(!existeAreaVigenciaAberta){
			lista.addErro("É necessário que haja pelo menos uma área de concentração com vigência em aberto.");
		}
		
		if(!lista.isEmpty()){
			throw new NegocioException(lista);
		}
	}
	
	private void validateListaAreaConcentracaoPrograma(Programa obj, ListaMensagemNegocio lista) {
		for(AreaConcentracaoPrograma area : obj.getAreasConcentracaoPrograma()){
			if(ValidatorUtil.isEmpty(area.getNome())){
				lista.addErro("Existe uma ou mais áreas de concentração com o nome vazio.");
			}
			
			if(!ValidatorUtil.validateCampoDate(area.getDataInclusao(), "", null)){
				lista.addErro("Existe uma ou mais áreas de concentração com a data de início inválida.");
			}else{
				if(ValidatorUtil.isNotEmpty(area.getDataExclusao()) && !ValidatorUtil.validateCampoDate(area.getDataExclusao(), "", null)){
					lista.addErro("Existe uma ou mais áreas de concentração com a data de fim inválida.");
				}
			}
			
			if(!CalendarUtil.isOrdemTemporal(obj.getDataInicioFuncionamento(), area.getDataInclusao(), true))
				lista.addErro("A data de início da área de concentração deve ser maior ou igual a data de início do programa.");
		}
	}

	public ListaMensagens validaAdicionarTipoRegimeLetivo(ProgramaTipoRegimeLetivo programaTipoRegimeLetivo, Programa obj){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(programaTipoRegimeLetivo.getTipoRegimeLetivo(), "Tipo de Regime Letivo", lista);
		if(ValidatorUtil.validateRequired(programaTipoRegimeLetivo.getAnoInicio(), "Ano de Início", lista)){
			if(programaTipoRegimeLetivo.getAnoInicio() > CalendarUtil.getAnoAtual()){
				lista.addErro("O ano de início deve ser anterior ou igual ao ano atual.");
			}
		}
		
		for(ProgramaTipoRegimeLetivo pt : obj.getHistoricoTipoRegimeLetivo()){
			if(pt.getAnoInicio() == programaTipoRegimeLetivo.getAnoInicio()){
				lista.addErro("Já existe um tipo de regime letivo para o ano informado.");
			}
		}
		
		return lista;
	}
	
	public void validaAdicionarAreaConcentracao(AreaConcentracaoPrograma areaConcentracao, Programa obj) throws NegocioException{
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(areaConcentracao.getNome()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Área de Concentração");
		
		if(ValidatorUtil.isEmpty(areaConcentracao.getDataInclusao()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data de Início");
		
		if(!ValidatorUtil.validateCampoDate(areaConcentracao.getDataInclusao(), "Data de Início", null))
			lista.addErro(MensagensArquitetura.DATA_INVALIDA, "Data de Início");
		
		if(!CalendarUtil.isOrdemTemporal(obj.getDataInicioFuncionamento(), areaConcentracao.getDataInclusao(), true))
			lista.addErro("A data de início da área de concentração deve ser maior ou igual a data de início do programa.");
		
		if(ValidatorUtil.isNotEmpty(areaConcentracao.getNome())) {
			for(AreaConcentracaoPrograma area : obj.getAreasConcentracaoPrograma()) {
				
				if(area.getNome().trim().equalsIgnoreCase(areaConcentracao.getNome().trim())){
					lista.addErro("Já existe uma área de concentração com o mesmo nome adicionada ao programa.");
					break;
				}
				
			}
		}
		
		if(!ValidatorUtil.isEmpty(areaConcentracao.getDataExclusao())) {
			if(ValidatorUtil.validaDate(areaConcentracao.getDataExclusao()))
				lista.addErro(MensagensArquitetura.DATA_INVALIDA, "Data de Fim");
			
			ValidatorUtil.validaOrdemTemporal(areaConcentracao.getDataInclusao(), areaConcentracao.getDataExclusao(), true, "Período", lista);
		}
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
		
	}
	
	public void validateRemoverAreaConcentracao(AreaConcentracaoPrograma areaConcentracao) throws NegocioException {
		if(areaConcentracao.getId() > 0){
			if(areaConcentracaoDao.possuiDependencias(areaConcentracao.getId())){
				throw new NegocioException("A Área de Concentração não pode ser removida, pois possui referência(s) associada(s) " +
								"com curso(s) ou disciplina(s) ou linha(s) de pesquisa ou " +
								"produção(ões) intelectual(is) ou programa(s) minter/dinter.");
			}
		}
	}
	
	public void validaRemoverProgramaInstituicaoEnsino(ProgramaInstituicaoEnsino programaIes) throws NegocioException {
		if(programaIesDao.existePiesNaFoto(programaIes.getId())){
			throw new NegocioException("Não é possível remover a instituição de ensino, pois existe um registro dela associada a alguma coleta de dados realizada.");
		}
	}
	
	private List<Pair<Date, Date>> getPeriodosPair(List<ProgramaIesPeriodo> periodos) {
		if(periodos==null)
			return null;
		
		List<Pair<Date, Date>> datas = new ArrayList<Pair<Date, Date>>();
		
		for(ProgramaIesPeriodo p: periodos)
			datas.add(new Pair<Date, Date>(p.getDataInclusao(), p.getDataExclusao()));
		
		return datas;
	}
	
	
	
}
