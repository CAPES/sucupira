package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.corporativo.dominio.VinculoEmprego;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.MotivoAfastamentoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AssociacaoDocenteMinterDinter;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteAfastamento;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dao.DadosColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.InformacoesContextoEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.AssociacaoDocenteMinterDinterDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DiscenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.DocenteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.MinterDinterColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ParticipanteColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.PosDocColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.dao.ProgramaInstituicaoEnsinoColetaDao;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.EnvioColetaHelper;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.NomeComparator;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.Pendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Verificador de pendências para a categoria de docente
 * @author Jusabe Samuel
 */
public class ExecutorVerificacaoPendenciaDocente extends AbstractExecutorVerificacaoPendencia {

	@Inject
	private DocenteColetaDao docenteDao;
	
	@Inject
	private ParticipanteColetaDao partExternoDao;
	
	@Inject
	private DiscenteColetaDao discenteDao;

	@Inject
	private PosDocColetaDao posDocColetaDao;
	
	@Inject
	private DocenteColetaDao docenteColetaDao;
	
	@Inject
	private DocenteRelacionamentoCategoriaDao drcDao;

    @Inject
    private AssociacaoDocenteMinterDinterDao associacaoDocenteMinterDinterDao;

    @Inject
    private MinterDinterColetaDao minterDinterColetaDao;
	
	@Inject
	private DadosColetaDao coletaDao;
	
	@Inject
	private ProgramaInstituicaoEnsinoColetaDao programaIesDao;
	
	@Inject
	private MotivoAfastamentoDao motivoAfastamentoDao;
	
	@Override
	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {
		this.categoria = ECategoriaVerificacaoPendencia.DOCENTE;
		this.parametros = parametros;
		this.observer = observer;
	}

	@Override
	public void executarVerificacao() {
		boolean nomesIguais = false;
		List<Docente> docentes = docenteColetaDao.findGeral(getAnoBaseCalendario(), getIdPrograma(), getIdInstituicaoEnsinoRede());

		if(isEmpty(docentes)){
			
			addPendenciaErro("O programa deve possuir ao menos um docente associado.");
			
		}else{

			HashSet<Long> idsRelacionamento = new HashSet<Long>();
			HashSet<Long> idsDocente = new HashSet<Long>();
			HashSet<Long> idsPessoa = new HashSet<Long>();
			
			
	        
			for(Docente docente : docentes){
				idsRelacionamento.add(docente.getRelacionamentoPessoa().getId());
				idsDocente.add(docente.getId());
				idsPessoa.add(docente.getPessoa().getId());
			}
			
			// verifica se existem docentes duplicados
			for (int i = 0; i < docentes.size(); i++) {
				Docente docenteAtual = docentes.get(i);
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(docenteAtual.getDataCadastro());
				int anoDocenteAtual = calendar.get(Calendar.YEAR);
				for (int j = i + 1; j < docentes.size(); j++) { // Comparando com os subsequentes
					Docente outroDocente = docentes.get(j);
					Calendar calendario = Calendar.getInstance();
					calendario.setTime(outroDocente.getDataCadastro());
					int anoOutroDocente = calendario.get(Calendar.YEAR);

					nomesIguais = NomeComparator.compararNomes(
							docenteAtual.getRelacionamentoPessoa().getPessoaFisica().getNmPessoa(),
							outroDocente.getRelacionamentoPessoa().getPessoaFisica().getNmPessoa());

					if (nomesIguais && docenteAtual.getdSIdentificadorRegistrado() != null 
						    && outroDocente.getdSIdentificadorRegistrado() != null 
						    && docenteAtual.getdSIdentificadorRegistrado().equals(outroDocente.getdSIdentificadorRegistrado()) 
						    && anoDocenteAtual == anoOutroDocente) {
						    
						    addPendenciaErro("O Docente " + docenteAtual.getRelacionamentoPessoa()
						        .getPessoaFisica().getNmPessoa() + " possui cadastro duplicado, favor corrigir.");
						}
				}
			}
			
			Map<Long, List<DocenteRelacionamentoCategoria>> mapCategorias = drcDao.findByDocenteAno(idsDocente, getAnoBaseCalendario(), false);

			Map<Docente, List<AssociacaoDocenteMinterDinter>> mapaDocenteMinterDinter = associacaoDocenteMinterDinterDao.findUltimasAssociacoesByDocentesAno(idsDocente, getAnoBaseCalendario());
			List<Long> idsDocentesMDSemInicio = associacaoDocenteMinterDinterDao.findDocentesPossuiAssociacaoInicioVazioByDocente(idsDocente);
			
            List<ProgramaMinterDinter> propostas = minterDinterColetaDao.findByAnoProgramaIes(getAnoBaseCalendario(), getIdPrograma(), 0);
			
			/* Recupera os docentes que são participantes/discente externo no mesmo programa, se existir. */
			Map<Pessoa, List<Pair<Date, Date>>> docentesParticipanteExterno = partExternoDao.findParticipanteExternos(idsPessoa, getIdPrograma(), getAnoBaseCalendario());
			Map<Pessoa, List<Pair<Date, Date>>> docentesDiscente = discenteDao.findDiscentes(idsPessoa, getIdPrograma(), getAnoBaseCalendario());
			Map<Pessoa, List<Pair<Date, Date>>> docentesPosDoc = posDocColetaDao.findDatasPosDocsByPessoaProgramaAno(idsPessoa, getIdPrograma(), getAnoBaseCalendario());
			
			InformacoesContextoEnvioColeta info = preencherInformacoesDocente(idsRelacionamento, idsDocente, idsPessoa);
			for(Docente docente : docentes){
				
				Pendencia pendencia = criarPendencia(docente.getNome().toUpperCase(), 
													isProgramaEmRede() ? docente.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino() : null,
													docente);
				
				List<DocenteRelacionamentoCategoria> categoriasDocente = mapCategorias.get(docente.getId());
				
				validateDadosObrigatorios(categoriasDocente, info, docente, pendencia);
				
				validateVigenciaCategoriasDocente(info.getDatasRelacionamentoPrograma().get(docente.getRelacionamentoPessoa()), pendencia);
						
				validateAfastamentosDocente((List<DocenteAfastamento>) info.getAfastamentosDocente().get(docente), pendencia);
				
				validateProgramaIes(info.getListaProgramaIes(), docente, pendencia);

				validateDuplicidadeParticipacao(docentesParticipanteExterno, docentesDiscente, docentesPosDoc, categoriasDocente, docente.getPessoa(), pendencia);
				
				validateCargaHorariaDocente(info.getCargaHorariaPessoa().get(docente.getRelacionamentoPessoa().getPessoaFisica()), categoriasDocente, pendencia);
				
				validateCategoriaDocente(categoriasDocente, info.getIdentificadoresPessoa().get(docente.getPessoa()), pendencia);

				validateDocenteMinterDinter(mapaDocenteMinterDinter, idsDocentesMDSemInicio, docente, propostas, pendencia);
				
				addPendencia(pendencia);
			}
			}
	}
	
	/**
	 * Valida se caso um docente esteja cadastrado usando passaporte e todas as suas categorias são de visitantes
	 * @param categoriasDocente
	 * @param identificadorRegistrado
	 * @param pendencia
	 */
	private void validateCategoriaDocente(List<DocenteRelacionamentoCategoria> categoriasDocente, IdentificadorRegistrado identificadorRegistrado, Pendencia pendencia) {
		//Se não é CPF e ORCID, então todas as categorias devem ser de visitante
		if(!identificadorRegistrado.getTipoIdentificadorRegistrado().isCPF()&&!identificadorRegistrado.getTipoIdentificadorRegistrado().isORCID()){
			for(DocenteRelacionamentoCategoria categoria : categoriasDocente){
				if(!categoria.getCategoriaDocente().isVisitante()){
					pendencia.addMensagemErro("  Apenas docentes com categoria de visitante podem ser cadastrados com tipo de documento passaporte.");
					break;
				}
			}
		}
	}
	
	private void validateDocenteMinterDinter(Map<Docente, List<AssociacaoDocenteMinterDinter>> mapaDocenteMinterDinter, List<Long> idsDocentesMDSemInicio, Docente docente, List<ProgramaMinterDinter> programasMD, Pendencia pendencia){
		
		if (idsDocentesMDSemInicio.contains(BigDecimal.valueOf(docente.getId())))
			pendencia.addMensagemErro("É necessário informar a data de início da atuação do docente no programa minter/dinter");
		
		if( mapaDocenteMinterDinter.containsKey(docente) ) {
			
		    List<AssociacaoDocenteMinterDinter> associacoes = mapaDocenteMinterDinter.get(docente);
		    for(AssociacaoDocenteMinterDinter associacao: associacoes) {
		    	Boolean coletado = false;
		        for(ProgramaMinterDinter mdColetado : programasMD) {
		            if(mdColetado.getId() == associacao.getProgramaMinterDinter().getId()) {
		                coletado = true;
                    }
                }
		        
		        if( ! coletado)
		        	pendencia.addMensagemErro("O docente está associado a proposta minter dinter que não será coletada no ano base do calendário.");
            }

            for(AssociacaoDocenteMinterDinter associacao: associacoes) {
            	if (ValidatorUtil.isEmpty(associacao.getDataInicio()))
            		pendencia.addMensagemErro("O vínculo do docente com um programa minter/dinter precisa ter uma data de início.");
            		
	            if (ValidatorUtil.isNotEmpty(associacao.getProgramaMinterDinter())){
	    			if ( associacao.getDataInicio().before(associacao.getProgramaMinterDinter().getInicio()) || 
	    				(associacao.getDataFim() != null && associacao.getProgramaMinterDinter().getFim() != null && associacao.getDataFim().after(associacao.getProgramaMinterDinter().getFim()))){
	    				pendencia.addMensagemErro("O período de vínculo do docente com um programa minter/dinter não pode ser anterior ou posterior o período do programa minter/dinter.");
	    			}
	    		}
            }
            
		}
		
	}

	/**
	 * Retorna todas as informações dos docentes
	 * @param idsRelacionamento
	 * @param idsDocente
	 * @param idsPessoa
	 * @return
	 */
	private InformacoesContextoEnvioColeta preencherInformacoesDocente(HashSet<Long> idsRelacionamento, HashSet<Long> idsDocente, HashSet<Long> idsPessoa) {
		
		Collection<Long> idDocentes = new ArrayList<Long>();
		
		for(Long docente : idsDocente){
			idDocentes.add(docente);
			
		}
		
		InformacoesContextoEnvioColeta info = new InformacoesContextoEnvioColeta();
		info.setIdentificadoresPessoa(coletaDao.findUltimoIdentificadorByPessoa(idsPessoa));
		info.setTitulosPessoa(coletaDao.findTituloMaisRecenteByPessoa(idsPessoa,getAnoBaseCalendario()));
		info.setAbreviaturasPessoa(coletaDao.findAbreviaturasByPessoa(idsPessoa));
		info.setEmailsPessoa(coletaDao.findEmailsByPessoa(idsPessoa));
		info.setAfastamentosDocente(docenteDao.findAfastamentoAtual(idDocentes,getAnoBaseCalendario()));
		info.setVinculosDocente(docenteDao.findVinculoMaisRecenteByRelacionamento(idsRelacionamento, getIdPrograma()));
		info.setDatasRelacionamentoPrograma(coletaDao.findDatasPrograma(idsRelacionamento, getIdPrograma()));
		info.setCargaHorariaPessoa(docenteDao.getTotaisCargaHorariaDocente(idsPessoa, getAnoBaseCalendario()));
		info.setListaProgramaIes(programaIesDao.findGeralProjetado(getAnoBaseCalendario(),  getIdPrograma()));
		
		return info;
	}

	/**
	 * Verifica se a IES do docente ainda é valida para o programa
	 * @param listaProgramaIes
	 * @param docente
	 * @param pendencia
	 */
	private void validateProgramaIes(List<ProgramaInstituicaoEnsino> listaProgramaIes, Docente docente, Pendencia pendencia) {
		if(!listaProgramaIes.contains(docente.getProgramaInstituicaoEnsino())){
			pendencia.addMensagemErro("O docente está associado a uma instituição de ensino não vinculada ao programa para o ano coletado. Para maiores informações entre em contato com a CAPES.");
		}
	}

	/**
	 * Valida se há duplicidade de papel no programa
	 * @param categorias
	 * @param pessoaDocente
	 * @param pendencia
	 */
	private void validateDuplicidadeParticipacao(Map<Pessoa, List<Pair<Date, Date>>> docentesParticipanteExterno, Map<Pessoa, List<Pair<Date, Date>>> docentesDiscente,
												 Map<Pessoa, List<Pair<Date, Date>>> docentesPosDoc, List<DocenteRelacionamentoCategoria> categorias, Pessoa pessoaDocente, Pendencia pendencia) {
		int numPendenciasInical = pendencia.getMensagens().size();
		
		for(DocenteRelacionamentoCategoria drc : categorias) {
			verificaDiscenteDocenteParticipante(docentesParticipanteExterno, docentesDiscente, docentesPosDoc, pessoaDocente, drc.getDtInicio(), drc.getDtFim(), pendencia);
			if(numPendenciasInical != pendencia.getMensagens().size()){
				break;
			}
		}
	}

	/**
	 * Valida a carga horária do docente no programa
	 * @param qtCargaHorariaDocente
	 * @param categorias
	 * @param pendencia
	 */
	private void validateCargaHorariaDocente(Long qtCargaHorariaDocente, List<DocenteRelacionamentoCategoria> categorias, Pendencia pendencia) {

		if(qtCargaHorariaDocente != null) {
			
			for(DocenteRelacionamentoCategoria drc : categorias){
				if(drc.getCategoriaDocente().isPermanente()){
					pendencia.addMensagemAviso(	"O docente totaliza " + 
												qtCargaHorariaDocente + 
												" horas de carga horária semanal como docente permanente considerando os programas nos quais é credenciado," +
												" neste e em outros programas.");
					break;
				}
			}
			
		}
	}

	/**
	 * Valida se o afastamento do docente
	 * @param afastamento
	 * @param pendencia
	 */
	private void validateAfastamentosDocente(List<DocenteAfastamento> afastamentos, Pendencia pendencia) {
		if(isNotEmpty(afastamentos)){
			for (DocenteAfastamento docenteAfastamento : afastamentos) {
				if(isEmpty(docenteAfastamento.getMotivoAfastamento()) || isNotEmpty(docenteAfastamento.getMotivoAfastamento().getDataFim())){
					pendencia.addMensagemErro("O motivo do afastamento associado ao docente é inválido.");
				}	
			}
			
		}
	}

	/**
	 * Valida se todos os dados obrigatórios estão sendo preenchidos
	 * @param listaCategoria
	 * @param info
	 * @param docente
	 * @param pendencia
	 */
	private void validateDadosObrigatorios(List<DocenteRelacionamentoCategoria> listaCategoria, InformacoesContextoEnvioColeta info, Docente docente, Pendencia pendencia) {
		ListaMensagens lista = new ListaMensagens();
		
		IdentificadorRegistrado identDocente = info.getIdentificadoresPessoa().get(docente.getRelacionamentoPessoa().getPessoaFisica());
		ValidatorUtil.validateRequired(identDocente, "CPF", lista);
		
		ValidatorUtil.validateRequired(docente.getRelacionamentoPessoa().getPessoaFisica(), "Pessoa", lista);
		ValidatorUtil.validateRequired(docente.getRelacionamentoPessoa().getPessoaFisica().getNmPessoa(), "Nome", lista);
		ValidatorUtil.validateRequired(docente.getRelacionamentoPessoa().getPessoaFisica().getDtNascimento(), "Data Nascimento", lista);
		ValidatorUtil.validateRequired(docente.getRelacionamentoPessoa().getPessoaFisica().getDescricaoTpGenero(), "Sexo", lista);
		ValidatorUtil.validateRequired(docente.getRelacionamentoPessoa().getPessoaFisica().getPais(), "Nacionalidade", lista);
		
		String emailDocente = info.getEmailsPessoa().get(docente.getRelacionamentoPessoa().getPessoaFisica());
		ValidatorUtil.validateRequired(emailDocente, "E-mail", lista);
		
		TituloPessoaFisica tituloAtual = info.getTitulosPessoa().get(docente.getRelacionamentoPessoa().getPessoaFisica());
		if(ValidatorUtil.validateRequired(tituloAtual, "Título", lista)){
			if(CalendarUtil.getAno(tituloAtual.getDataFimTitulo()) > getAnoBaseCalendario())
				pendencia.addMensagemErro("O docente possui o ano de titulação maior que o ano base coletado.");
			ValidatorUtil.validateRequired(tituloAtual.getGrauAcademico(), "Nível", lista);
			ValidatorUtil.validateRequired(tituloAtual.getDataFimTitulo(), "Data da Titulação", lista);
			ValidatorUtil.validateRequired(tituloAtual.getAreaConhecimento(), "Área Conhecimento", lista);
			
			if(ValidatorUtil.validateRequired(tituloAtual.getInstituicaoEnsino(), "Instituição de Ensino", lista)){
				ValidatorUtil.validateRequired(tituloAtual.getInstituicaoEnsino().getPais(), "País da Instituição de Ensino", lista);
			}
			
			Integer anoTitulacao = CalendarUtil.getAno(tituloAtual.getDataFimTitulo());
	        if(tituloAtual.getGrauAcademico().getId() == GrauAcademico.DOUTORADO_PROFISSIONAL 
	                && tituloAtual.getInstituicaoEnsino().getPais().isPaisBrasil()
	                && anoTitulacao < 2019)
	            pendencia.addMensagemErro("Verifique a titulação do docente, o doutorado profissional foi regulamentado pela CAPES em 2019.");
		}else {
			pendencia.addMensagemErro("Dados de titulação: dados obrigatórios não preenchidos.");
		}
		
		NomeAbnt abreviatura = info.getAbreviaturasPessoa().get(docente.getRelacionamentoPessoa().getPessoaFisica());
		ValidatorUtil.validateRequired(abreviatura, "Abreviatura", lista);
		
		VinculoEmprego vinculoAtual = info.getVinculosDocente().get(docente.getRelacionamentoPessoa());
		if(ValidatorUtil.validateRequired(vinculoAtual, "Vínculo", lista)){
			ValidatorUtil.validateRequired(vinculoAtual.getDataInicio(), "Data Inicio", lista);
			ValidatorUtil.validateRequired(vinculoAtual.getTipoVinculo(), "Tipo do Vínculo", lista);
			ValidatorUtil.validateRequired(vinculoAtual.getTipoRegimeTrabalho(), "Regime de Trabalho", lista);				
		}			
		
		for(DocenteRelacionamentoCategoria drc : listaCategoria) {
			ValidatorUtil.validateRequired(drc.getDtInicio(), "Data Início Categoria", lista);
			ValidatorUtil.validateRequired(drc.getCargaHorariaSemanal(), "Carga Horária Semanal", lista);				
		}			
		
		if(!lista.isEmpty()){
			pendencia.addMensagemErro("Há dados obrigatórios que não foram informados.");
		}
	}

	/**
	 * Valida as categorias do docente em um determinado ano
	 * @param info
	 * @param docente
	 * @param pendencias
	 */
	private void validateVigenciaCategoriasDocente(List<Pair<Date, Date>> listaDatas, Pendencia pendencia) {
		if(parametros.getPrograma().getDataInicioFuncionamento() != null){
			for(Pair<Date, Date> pair : listaDatas){
				if(!CalendarUtil.isOrdemTemporal(parametros.getPrograma().getDataInicioFuncionamento(), pair.getFirst(), true)){
					String dataInicioFormatada = StringUtil.formataData(parametros.getPrograma().getDataInicioFuncionamento());
					pendencia.addMensagemErro(	"O docente possui categorias com vigências anteriores à data de início do programa "+dataInicioFormatada+". " +
												"Todas as suas vigências devem ser iguais ou posteriores à data de início do programa.");
				}
			}
		}
		if(CalendarUtil.isConcomitante(listaDatas)){
			pendencia.addMensagemErro("O docente possui categorias com vigências concomitantes ou há mais de uma categoria ativa no programa.");
		}
	}
	
	/**
	 * Verifica se o docente também é um participante externo ou discente no mesmo programa, e este discente possui um status de saída
	 * @param docentesParticipanteExterno
	 * @param docentesDiscente
	 * @param pessoa
	 * @param dtInicio
	 * @param dtFim
	 * @param pendencia
	 */
	private void verificaDiscenteDocenteParticipante(Map<Pessoa, List<Pair<Date, Date>>> docentesParticipanteExterno, Map<Pessoa, List<Pair<Date, Date>>> docentesDiscente,
													 Map<Pessoa, List<Pair<Date, Date>>> docentesPosDoc, Pessoa pessoa, Date dtInicio, Date dtFim, Pendencia pendencia) {
		
		EnvioColetaHelper.verificaDiscenteDocenteParticipantePosDoc(docentesDiscente, TipoRelacionamentoPessoa.TIPO_DISCENCIA,
														pessoa, TipoRelacionamentoPessoa.TIPO_DOCENCIA, 
														dtInicio, dtFim, 
														pendencia, 
														parametros.getCalendario());
		
		EnvioColetaHelper.verificaDiscenteDocenteParticipantePosDoc(docentesParticipanteExterno, TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO,
														pessoa, TipoRelacionamentoPessoa.TIPO_DOCENCIA, 
														dtInicio, dtFim,
														pendencia, 
														parametros.getCalendario());

		EnvioColetaHelper.verificaDiscenteDocenteParticipantePosDoc(docentesPosDoc, TipoRelacionamentoPessoa.TIPO_RELACIONAMENTO_PESQUISA_POS_DOC,
														pessoa, TipoRelacionamentoPessoa.TIPO_DOCENCIA,
														dtInicio, dtFim,
														pendencia,
														parametros.getCalendario());
		
		
	}
	
		
}
