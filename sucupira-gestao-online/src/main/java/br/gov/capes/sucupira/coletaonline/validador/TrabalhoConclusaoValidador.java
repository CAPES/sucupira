package br.gov.capes.sucupira.coletaonline.validador;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.discentelegado.dominio.DiscenteLegado;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocVinculoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoOrientadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.BancaExaminadora;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.PosDocVinculo;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoFinanciador;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
import br.gov.capes.sucupira.coletaonline.integracaodiscentelegado.ServicoDiscenteLegado;
import br.gov.capes.sucupira.coletaonline.negocio.OrientacaoHelper;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
public class TrabalhoConclusaoValidador extends SucupiraMBean<TrabalhoConclusao> {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Inject
	private DiscenteSituacaoCursoDao discenteSituacaoCursoDao;
	
	@Inject
	private DiscenteSituacaoDao discenteSituacaoDao;
	
	@Inject
	private IdentificadorRegistradoDao identificadorDao;
	
	@Inject
	private ServicoDiscenteLegado servicoDiscenteLegado;
	
	@Inject
    private PosDocVinculoDao posDocVinculoDao;
	
	@Inject
    private EgressoDao egressoDao;
	
	public void validaCadastro(TrabalhoConclusao tcc, Discente discenteAutor, TrabalhoConclusaoOrientador orientador) throws NegocioException {
		
		ListaMensagens lista = new ListaMensagens();
		
		if(tcc.isConsistente() && (tcc.getIdArquivo() == null || tcc.getIdArquivo() == 0)) 
			lista.addErro("Não é possível cadastrar um trabalho de conclusão sem anexar o documento do mesmo.");
		
		if(discenteAutor.getSituacaoAtual().getDiscenteSituacao().isMudancaComDefesa() && 
				!CalendarUtil.descartarHoras(discenteAutor.getDataMatricula()).after(CalendarUtil.descartarHoras(tcc.getProducao().getDataProducao()))&&
				!CalendarUtil.equals(discenteAutor.getDataMatricula(), tcc.getProducao().getDataProducao()) 
				)
			lista.addErro("A data de matrícula no doutorado não pode ser menor que a data de defesa.");
		
		
		if(!discenteAutor.getGrauAcademico().isMestradoOrDoutorado())
			lista.addErro("O Discente não é aluno de Mestrado ou Doutorado.");
		
		TrabalhoConclusaoOrientador trabOri = getDao(TrabalhoConclusaoOrientadorDao.class).findByDiscente(discenteAutor.getId());
		
		if(trabOri != null && trabOri.getTrabalhoConclusao().getId() != tcc.getId())
			lista.addErro("O discente já possui trabalho de conclusão para o programa.");
		
		if(ValidatorUtil.isNotEmpty(orientador) && ValidatorUtil.isEmpty(orientador.getOrientacao())) 
			lista.addErro("O discente selecionado não possui um orientador principal vigente cadastrado. Por favor, verifique o período de orientação.");
		
		for (Orientacao o : discenteAutor.getOrientadores()) {
			if (o.getInicio().after(tcc.getProducao().getDataProducao()))
				lista.addErro("O Discente não pode possuir orientação com início após a data de defesa.");
		}
		
		if(tcc.getId() == 0){
			
			DiscenteSituacaoCurso dscAtualBanco = getDao(DiscenteSituacaoCursoDao.class).findAtualByDiscente(discenteAutor.getId());
			
			if(dscAtualBanco.isSaida() && !dscAtualBanco.getDiscenteSituacao().isMudancaSemDefesa())
				lista.addErro("O discente encontra-se inativo no programa.");

			if( 
				discenteAutor.getGrauAcademico().isMestradoAcademico() && //É aluno de metrado
				discenteAutor.getSituacaoAtual().getDiscenteSituacao().isTitulado() && //Esta indo para TITULADO
				dscAtualBanco.getDiscenteSituacao().isMudancaSemDefesa() && //Atualmente esta com situacao Mudanca sem Defesa
				CalendarUtil.calculoDias(dscAtualBanco.getData(), tcc.getProducao().getDataProducao()) > 90 //Não passou mais de 3 meses
			) {
				lista.addErro("Para discentes com situação atual mudança de nível sem defesa, o prazo máximo para titulação é de 90 dias, a contar de "+StringUtil.formataData(dscAtualBanco.getData())+ "." );
			}
		}

		discenteAutor.setDiscenteLegado(new DiscenteLegado());
		
		discenteAutor.setIdentificador(identificadorDao.findProjetadoByTipoPessoa(TipoIdentificadorRegistrado.CPF, discenteAutor.getPessoa().getId()));
		
		if(servicoDiscenteLegado.isSacFechado(discenteAutor))
			lista.addErro("Não é possível cadastrar o trabalho de conclusão do discente bolsista, pois o SAC (Sistema de "
					+ "Acompanhamento de Concessões) encontra-se fechado.");
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
		
	}
	
	
	public boolean validaDadosGerais(TrabalhoConclusao tcc, Discente discenteAutor, String abreviatura, boolean isModalidadeProfissional) throws DAOException, NegocioException {
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(tcc.getProducao().getNome(), "Título", lista);
		ValidatorUtil.validateRequired(abreviatura, "Abreviatura", lista);
		
		if(isModalidadeProfissional)
			ValidatorUtil.validateRequired(tcc.getProducao().getSubtipo(), "Tipo de Trabalho de Conclusão", lista);
		
		boolean isValid = validaDiscente(lista, discenteAutor, tcc);
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);

		return isValid;
	}
	
	public void validaDetalhamento(TrabalhoConclusao tcc) throws NegocioException {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(tcc.getTxResumo(), "Resumo", lista);
		ValidatorUtil.validateMaxCaracteres(tcc.getTxResumo(), 32000, "Resumo", lista);
		
		ValidatorUtil.validateRequired(tcc.getTxPalavraChave(), "Palavras-chave", lista);
		ValidatorUtil.validateMaxCaracteres(tcc.getTxPalavraChave(), 500, "Palavras-chave", lista);
		
		ValidatorUtil.validateRequired(tcc.getTxAbstract(), "Abstract", lista);
		ValidatorUtil.validateMaxCaracteres(tcc.getTxAbstract(), 32000, "Abstract", lista);
		
		ValidatorUtil.validateRequired(tcc.getTxKeyword(), "Keywords", lista);
		ValidatorUtil.validateMaxCaracteres(tcc.getTxKeyword(), 500, "Keywords", lista);

		ValidatorUtil.validateMaxCaracteres(tcc.getQtVolume(), 10, "Volume", lista);
		ValidatorUtil.validateMaxCaracteres(tcc.getDsBibliotecaDepositaria(), 1_000, "Biblioteca depositária", lista);
		
		ValidatorUtil.validateRequired(tcc.getIdioma().getId(), "Idioma", lista);
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
		
	}
	
	public ListaMensagens validaBancaExaminadora(TrabalhoConclusao tcc, Discente discenteAutor, TrabalhoConclusaoOrientador orientador, 
			Orientacao orientacaoAux, boolean isAlterarOrientador) throws DAOException, ConfiguracaoAmbienteException, NegocioException {
		
		ListaMensagens lista = new ListaMensagens();
		
		if(ValidatorUtil.isEmpty(discenteAutor)) {
			lista.addErro("Problema na inserção do discente como autor do trabalho de conclusão. Por favor, inserir novamente esta informação");
		}
			
		DiscenteSituacaoCurso dscMatricula = discenteSituacaoCursoDao.findSituacaoMatricula(discenteAutor.getId());

		if(ValidatorUtil.isEmpty(dscMatricula)) {
			lista.addErro("Não foi encontrada a matrícula do discente autor do Trabalho de Conlusão.");
		}
		
		discenteAutor.setSituacao(discenteSituacaoDao.findProjetadoById(discenteAutor.getSituacaoAtual().getDiscenteSituacao().getId()));
		
		discenteAutor.setDataAlteracaoSituacao(tcc.getProducao().getDataProducao());
		
		OrientacaoHelper.atualizaIndexColecaoOrientadores(discenteAutor.getOrientadores());
		
		orientador.getOrientacao().setIndexColecao(discenteAutor.getOrientadores().indexOf(orientador.getOrientacao()));
		
		if(isAlterarOrientador)	
			orientacaoAux.setIndexColecao(orientador.getOrientacao().getIndexColecao());
		
		lista.addAll(OrientacaoHelper.validateOrientador(isAlterarOrientador ? orientacaoAux : orientador.getOrientacao(), discenteAutor, dscMatricula, getGenericDao()));
		
		if(isAlterarOrientador){
			if(orientacaoAux.getFim() != null && orientacaoAux.getFim().before(discenteAutor.getDataAlteracaoSituacao()))
				lista.addErro("Fim da Orientação: Deve ser maior ou igual a data do trabalho de conclusão "+StringUtil.formataData(discenteAutor.getDataAlteracaoSituacao()));
		}else if(orientador.getOrientacao().getFim() != null && orientador.getOrientacao().getFim().before(discenteAutor.getDataAlteracaoSituacao()))
			lista.addErro("Fim da Orientação: Deve ser maior ou igual a data do trabalho de conclusão "+StringUtil.formataData(discenteAutor.getDataAlteracaoSituacao()));
		
		if(ValidatorUtil.isEmpty(tcc.getMembrosBancaSemOrientador()) && !tcc.isOrienPrincipalPartBanca()) {
			lista.addErro("Deve ser informado ao menos um membro para a Banca Examinadora.");
		}	
		
		if(!isAlterarOrientador && !lista.isEmpty())
			throw new NegocioException(lista);
		
		return lista;
	}
	
	public ListaMensagens validaAddMembro(BancaExaminadora membroBancaExaminadora, Discente discenteAutor, TrabalhoConclusaoOrientador orientador, TrabalhoConclusao obj, ListaMensagens lista) throws NegocioException {
		
		boolean adderro = (	membroBancaExaminadora.getCategoria().isDocente() && isEmpty(membroBancaExaminadora.getDocente()) ||
				membroBancaExaminadora.getCategoria().isDiscente() && isEmpty(membroBancaExaminadora.getDiscente()) ||
				membroBancaExaminadora.getCategoria().isParticipanteExterno() && isEmpty(membroBancaExaminadora.getPartExterno()) ||
				membroBancaExaminadora.getCategoria().isPosDoc() && isEmpty(membroBancaExaminadora.getPosDoc()) ||
                membroBancaExaminadora.getCategoria().isEgresso() && isEmpty(membroBancaExaminadora.getEgresso())    );
		
		if(adderro){
			lista.addErro(	"Por favor, selecione um "+
						membroBancaExaminadora.getCategoria().getDescricaoEstatica().toLowerCase()+
						" válido, pois "+membroBancaExaminadora.getCategoria().getDescricaoEstatica().toLowerCase()+
						" o informado não existe ou não foi selecionado corretamente.");
		}else{
		
			if( discenteAutor != null &&
			        (discenteAutor.getRelacionamentoPessoa().getSubPapel().getPessoa().getId() == membroBancaExaminadora.getRelacionamentoPessoa().getSubPapel().getPessoa().getId()))
				lista.addErro("O discente do trabalho não poder ser membro da banca.");
			
			if(	orientador != null && orientador.getRelacionamentoOrientador() != null && orientador.getRelacionamentoOrientador().getId() == membroBancaExaminadora.getRelacionamentoPessoa().getId())
				lista.addErro("A pessoa selecionada é o orientador principal do discente.");
			
			for (BancaExaminadora m : obj.getMembrosBancaExaminadora()) {
				if (m.getRelacionamentoPessoa().getId() == membroBancaExaminadora.getRelacionamentoPessoa().getId())
					lista.addErro("O "+membroBancaExaminadora.getCategoria().getDescricaoEstatica().toLowerCase()+" já está associado a banca examinadora.");
			}
			
			if (membroBancaExaminadora.getCategoria().isPosDoc()) {
				
				PosDoc posdoc = membroBancaExaminadora.getPosDoc();
				
				List<PosDocVinculo> vinculos = posDocVinculoDao.findVinculos(posdoc.getId());
				
				boolean possuiVinculoNaData = false;
				for (PosDocVinculo vinculo : vinculos) {
					if (obj.getProducao().getDataProducao().after(vinculo.getDataInicio()) && 
							(vinculo.getDataFim() == null || obj.getProducao().getDataProducao().before(vinculo.getDataFim())))
						possuiVinculoNaData = true;
				}
				if (!possuiVinculoNaData)
					lista.addErro("O Pós-Doc não possui vínculo ativo na data do trabalho de conclusão de curso.");
			}
			
			if(membroBancaExaminadora.getCategoria().isEgresso()) {
			
			    Egresso egresso = membroBancaExaminadora.getEgresso();
			
			    List<Long> idsEgresso = new ArrayList<Long>();
			    idsEgresso.add(egresso.getId());
			    
			    Map<Long, Date> mapaEgressoDataTitulacao = egressoDao.findMapIdEgressoDataTitulacao(idsEgresso);
			    Date dataTitulacaoEgresso = mapaEgressoDataTitulacao.get(egresso.getId());
			    Date dataTitulacaoMaisUm = CalendarUtil.incrementarDias(dataTitulacaoEgresso,1);
			    
			    if( dataTitulacaoMaisUm.getTime() > obj.getProducao().getDataProducao().getTime() ) {
			        lista.addErro("O período de participação do egresso " + egresso.getPessoaFisica().getNmPessoa() + " no trabalho de conclusão deve ser posterior à sua titulação como discente no programa.");
			    }
			
			}
		}
		
		return lista;
	}
	
	public ListaMensagens validaAddFinanciador(TrabalhoConclusao obj, TrabalhoConclusaoFinanciador trabalhoConclusaoFinanciador, ListaMensagens lista) throws NegocioException {
		
		if (ValidatorUtil.isEmpty(trabalhoConclusaoFinanciador.getProgramaFinanciador()) || isEmpty(trabalhoConclusaoFinanciador.getProgramaFinanciador().getId())) {
			lista.addErro("Financiador: Campo de preenchimento obrigatório");
		}
		
		if (trabalhoConclusaoFinanciador.getQtMeses() <= 0) {
			lista.addErro("O Número de Meses informado deve ser maior que 0 (zero).");
		}
		
		for (TrabalhoConclusaoFinanciador tcf : obj.getFinanciadores()) {
			if (trabalhoConclusaoFinanciador.getProgramaFinanciador().getId() == tcf.getProgramaFinanciador().getId()) {
				lista.addErro("A agência financiadora informada já foi inserida anteriormente.");
				break;
			}
		}
		
		return lista;
	}
	
	public void validaDocumentosEJustificativa(TrabalhoConclusao tcc) throws DAOException, ConfiguracaoAmbienteException, NegocioException {
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(tcc.getArquivo(), "Documento", lista);		
		
		if(!tcc.isDivulgacaoAutorizada() && tcc.getDsJustificativa().length() < 10) {
			lista.addErro("A justificativa deve ter no mìnimo 10 caracteres");
		}
		
		if(tcc.isDivulgacaoAutorizada()) {
			tcc.setDsJustificativa(null);
		}
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	private boolean validaDiscente(ListaMensagens lista, Discente discenteAutor, TrabalhoConclusao tcc) throws NegocioException {
		
		ValidatorUtil.validateRequired(discenteAutor, "Discente", lista);
		
		boolean isValid = false;
		
		if(!isEmpty(discenteAutor)){
			
			if(discenteAutor.getSituacaoAtual()!=null && discenteAutor.getSituacaoAtual().getDiscenteSituacao()!=null &&
	                discenteAutor.getSituacaoAtual().getDiscenteSituacao().getId() == DiscenteSituacao.MUDANCA_COM_DEFESA) {
	            ValidatorUtil.validaDataMaiorDataAtual(tcc.getProducao().getDataProducao(), "Data da Matrícula no Doutorado", lista);
	        }
			
			ValidatorUtil.validateRequired(discenteAutor.getSituacaoAtual().getDiscenteSituacao(), "Nova Situação", lista);

			if(!isEmpty(tcc.getProducao().getDataProducao())) {
				isValid = ValidatorUtil.validateCampoDate(tcc.getProducao().getDataProducao(), "Data de defesa", lista);
				if(isValid) {
					ValidatorUtil.validaDataMaiorDataAtual(tcc.getProducao().getDataProducao(), "Data de defesa", lista);
				}else {
					tcc.getProducao().setDataProducao(null);
				}
			}else{
				ValidatorUtil.validateRequired(tcc.getProducao().getDataProducao(), "Data de defesa", lista);	
			}
			
			if(!ValidatorUtil.isEmpty(discenteAutor.getSituacaoAtual().getDiscenteSituacao()) && discenteAutor.getSituacaoAtual().getDiscenteSituacao().isMudancaComDefesa())
				ValidatorUtil.validateRequired(discenteAutor.getDataMatricula(), "Data de Matrícula", lista);
			
			if(isValid){
				Date dataMatricula = discenteSituacaoCursoDao.findDataMatriculaDiscente(discenteAutor.getId());
				if(tcc.getProducao().getDataProducao().before(dataMatricula))
					lista.addErro("A data de defesa deve ser posterior a data de matricula do discente: "+StringUtil.formataData(dataMatricula)+".");
			}
			
		}
		
		return isValid;
	}
	

}
