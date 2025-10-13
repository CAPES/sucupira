package br.gov.capes.sucupira.coletaonline.negocio;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.AutorProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.PosDocVinculo;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

/**
 * Classe responsável por realizar as validações de regras de negócios do caso de uso SUC_RIN_UC088 - Manter Pós-Doc
 */

@Named
public class PosDocValidador implements Serializable {

	private static final long serialVersionUID = -8748204337825135017L;

	public static final String TRANSACAO = "coletaOnline_posDoc_gerenciar";

    /**
     * Enumeração responsável por conter as mensagens de negócio dos casos de uso relacinados a {@link PosDoc}.
     */
    enum MensagemValidacaoPosDoc {

        MSG010("%s: Campo de preenchimento obrigatório."),

        MSG016("%s: Data final deve ser igual ou posterior à data inicial."),

        MSG019("Não existem dados cadastrados para a pesquisa realizada."),

        MSG050("O formato de e-mail informado não é válido."),

        MSG077("%s: Formato de data inválido."),

        MSG215("É necessário indicar uma abreviatura como principal."),

        MSG226("%s: Informe uma data menor ou igual à data atual"),

        MSG245("Abreviatura informado(a) já existe no sistema."),

        MSG267("Favor informar uma data de fim de vínculo que seja maior ou igual a todas as datas de início de tipo de participação."),

        MSG533("A data de nascimento deve ser no mínimo dezoito anos anterior à data atual."),

        MSG536("%s: Informe uma data menor ou igual à data atual."),

        MSG540("CPF inexistente na base da Receita Federal."),

        MSG541("%s: O ano inserido deve ser menor ou igual ao ano atual."),

        MSG542("Não pode haver período concomitante para um tipo de participação já informado."),

        MSG545("%s: Ano informado é inválido."),

        MSG595("É necessário selecionar um programa."),

        MSG782("Pós-doc cadastrado(a) com sucesso."),

        MSG783("Pós-doc foi alterado(a) com sucesso."),

        MSG784("Pós-doc foi removido(a) com sucesso"),

        MSG785("O pós-doc foi desvinculado com sucesso"),

        MSG786("Deseja realmente retornar o vínculo deste pós-doc com o programa?"),

        MSG787("Não é possível cadastrar o pós-doc, pois, ele já possui associação com o programa."),

        MSG788("O pós-doc não pode ser removido, pois, possui referência(s) com projeto(s) de pesquisa."),

        MSG789("O pós-doc não pode ser removido, pois, possui referência(s) com turma(s) no programa no ano atual ou em outros anos."),

        MSG790("O pós-doc não pode ser removido, pois possui referência com alguma produção intelectual no ano atual ou em outros anos."),

        MSG791("O pós-doc não pode ser removido, pois possui referência(s) com banca(s) de trabalho de conclusão no ano atual ou em outros anos."),
        
        MSG792("O pós-doc não pode ser removido, pois possui referência(s) em coorientação(ões) com data posterior à informada."),

        MSG794("Para que seja possível cadastrar o pós-doc é necessário que suas datas de vínculos com o programa sejam maiores ou iguais à data da associação da instituição de ensino com o programa (%s)."),

        MSG795("O pós-doc não pode ser desvinculado na data informada, pois, ele possui referência(s) em alguma produção intelectual com data posterior à informada."),

        MSG796("O pós-doc não pode ser desvinculado na data informada, pois ele possui referência(s) em banca(s) de trabalho de conclusão com data posterior à informada."),

        MSG797("O pós-doc não pode ser desvinculado na data informada, pois ele possui referência(s) em projeto(s) de pesquisa com data posterior à informada."),

        MSG798("O Pós-doc não pode ser desvinculado pois possui vínculo em turmas de ano posterior ao ano da desvinculação."),

        MSG799("O pós-doc não pode ser desvinculado, pois, ele possui referência(s) em coorientação(ões) com data posterior à informada."),

        MSG800("O pós-doc foi vinculado com sucesso"),

        MSG801("Bolsa(s) Declaratória(s) associada(s) ao pós-doc com sucesso."),
        
        MSG802("O campo ORCid é inválido.");

        public String mensagem;

        MensagemValidacaoPosDoc(String mensagem) {
            this.mensagem = mensagem;
        }
    }

    @Inject
    private PosDocDao posDocDao;

    @Inject
    private AutorProducaoDao autorProducaoDao;

    @Inject
    private BancaExaminadoraDao bancaExaminadoraDao;

    @Inject
    private MembroProjetoDao membroProjetoDao;

    @Inject
    private DocenteTurmaDao docenteTurmaDao;

    @Inject
    private OrientacaoDao orientacaoDao;

    @Inject
    private DiscenteDao discenteDao;

    @Inject
    private DocenteDao docenteDao;

    @Inject
    private ParticipanteExternoDao participanteExternoDao;
    
    @Inject
	private AutorProducaoDao daoAutorProducao;

    public void validaCadastro(PosDoc posDoc) throws NegocioException, DAOException {
        if (posDoc == null)
            throw new NegocioException("Dados do Pós-Doc não informados.");

        if (ValidatorUtil.isEmpty(posDoc.getProgramaInstituicaoEnsino())
                || ValidatorUtil.isEmpty(posDoc.getProgramaInstituicaoEnsino().getPrograma()))
            throw new NegocioException("Dados obrigatórios do Pós-Doc não foram informados.");

        for (PosDocVinculo vinculo : posDoc.getVinculos()){
        	if (ValidatorUtil.isEmpty(vinculo.getDataInicio()))
        		throw new NegocioException("Dados obrigatórios do Pós-Doc não foram informados.");
        }
        
        if (ValidatorUtil.isEmpty(posDoc) && posDoc.getPessoa().getId() > 0) {
            PosDoc posDocBanco = posDocDao.findPosDoc(null,null, posDoc.getPessoa().getId(), null, posDoc.getPrograma().getId(), null, null);

            if (ValidatorUtil.isNotEmpty(posDocBanco))
                throw new NegocioException(MensagemValidacaoPosDoc.MSG787.mensagem);
        }
        
        if(posDoc.getPessoa().getId() > 0)
        	validaVinculacaoPosDocOutrasCategorias(posDoc);

//        if (CalendarUtil.getIdade(posDoc.getPessoaFisica().getDtNascimento()) < 18)
//            throw new NegocioException(MensagemValidacaoPosDoc.MSG533.mensagem);
//        
//        if (posDoc.getPessoaFisica().getIdentificadoresRegistrados() != null) {
//        	for (IdentificadorRegistrado ir : posDoc.getPessoaFisica().getIdentificadoresRegistrados()) {
//        		if (TipoIdentificadorRegistrado.ORCID == ir.getTipoIdentificadorRegistrado().getId() && ir.getId() == 0 
//        				&& ValidatorUtil.isNotEmpty(ir.getNumeroIdentificadorRegistrado()) 
//        				&& !ValidatorUtil.isORCIdValido(ir.getNumeroIdentificadorRegistrado())) {
//        			throw new NegocioException(MensagemValidacaoPosDoc.MSG802.mensagem);
//        		}
//        	}
//        }
        
        int countVinculosAbertos = 0;
        boolean existeVinculoAberto = false;
        List<Pair<Date, Date>> datasVinculos = new ArrayList<>();
        ListaMensagemNegocio erros = new ListaMensagemNegocio();
        for (PosDocVinculo vinculo : posDoc.getVinculos()){
	        
	        if (ValidatorUtil.isEmpty(vinculo.getDataInicio()))
	        	erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data de Início");
	        
	        if (vinculo.getDataInicio() != null){

	        	if (vinculo.getDataInicio().before(posDoc.getProgramaInstituicaoEnsino().getPeriodoAtual().getDataInclusao()))
		            erros.addErro(MensagemValidacaoPosDoc.MSG794.mensagem, StringUtil.formataData(posDoc.getProgramaInstituicaoEnsino().getPeriodoAtual().getDataInclusao(), "dd/MM/yyyy"));
	        	
	    		if(vinculo.getDataFim() != null){
	    			
	    			if (!CalendarUtil.isOrdemTemporal(vinculo.getDataInicio(), vinculo.getDataFim(), false))
	    				erros.addErro(PosDocValidador.MensagemValidacaoPosDoc.MSG267.mensagem);
	    			
	    			if (vinculo.getDataFim().after(new Date()))
	    				erros.addErro(MensagemValidacaoPosDoc.MSG536.mensagem, "Data Fim");	
	    		}
	    		
	    		if (vinculo.getDataInicio().after(new Date()))
	    			erros.addErro(PosDocValidador.MensagemValidacaoPosDoc.MSG536.mensagem, "Data Ínicio");	
	    	
	    	}
	        
	        if (!erros.isEmpty())
	        	throw new NegocioException(erros);
	              
	        datasVinculos.add(new Pair<Date, Date>(vinculo.getDataInicio(), vinculo.getDataFim()));
	        
	        if (ValidatorUtil.isEmpty(vinculo.getDataFim())) {
	        	countVinculosAbertos++;
	        	
	        	if (vinculo.getId() > 0) {
	        		existeVinculoAberto = true;
	        	}
	        }
        }
	     
        if (countVinculosAbertos > 1 && existeVinculoAberto) {
        	throw new NegocioException("O Pós-Doc já possui um vínculo ativo neste programa. Não é possível adicionar um vínculo com data após este vínculo ativo.");
        }
        
        if (CalendarUtil.isConcomitante(datasVinculos)) {
        	throw new NegocioException("Não pode haver concomitante entre os vínculos do pós-doc.");
        }
        
        //Se não é cadastro, então é alteração do pós-doc
        
        if (posDoc.getId() > 0) {
        		validateVinculosPosDoc(posDoc);
		}
        
		
		membroProjetoDao.clearSession();
    }
    
    public void validateVinculosPosDoc(PosDoc posDoc) throws NegocioException {
    	
    	ListaMensagens lista = new ListaMensagens();
    	
    	validateVinculosTurmas(posDoc, posDoc.getPrograma());
    	
        if(!validatePeriodoConcomitanteOrientacao(posDoc)) {
        	lista.addErro("O pós-doc não pode ser desvinculado na data informada, pois possui referência(s) em orientação(ões) com data inicial maior que a data fim do vínculo informada.");
        }
        if(!validatePeriodoConcomitanteProjeto(posDoc)) {
        	lista.addErro(MensagemValidacaoPosDoc.MSG797.mensagem);
        }
        
        if(!lista.isEmpty())
        	throw new NegocioException(lista);
    	
    }

    public void validaRemocao(PosDoc posDoc) throws NegocioException {
        if (posDoc == null)
            throw new NegocioException("Dados do Pós-Doc não informados.");
        
        ListaMensagemNegocio listaMensagens = new ListaMensagemNegocio();

        if(ValidatorUtil.isNotEmpty(daoAutorProducao.findByRelacionamentoPrograma(posDoc.getRelacionamentoPessoa().getId(), posDoc.getPrograma().getId())))
        	listaMensagens.addErro(MensagemValidacaoPosDoc.MSG790.mensagem);

        if (bancaExaminadoraDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, posDoc.getId(), 0) > 0)
        	listaMensagens.addErro(MensagemValidacaoPosDoc.MSG791.mensagem);
        
        if (membroProjetoDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, posDoc.getId(), 0) > 0)
        	listaMensagens.addErro(MensagemValidacaoPosDoc.MSG788.mensagem);

        if (docenteTurmaDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, posDoc.getId(), 0) > 0)
        	listaMensagens.addErro(MensagemValidacaoPosDoc.MSG789.mensagem);
        
        if (orientacaoDao.findQntOrientacaoByCategoriaPrograma(0, 0, posDoc.getId(), posDoc.getPrograma().getId(), posDoc.getVinculoAtual().getDataFim()) > 0)
        	listaMensagens.addErro(MensagemValidacaoPosDoc.MSG792.mensagem);
        
        if(!listaMensagens.isEmpty())
        	throw new NegocioException(listaMensagens);
    }

    public void validaDesvinculacao(PosDoc posDoc) throws NegocioException {
        if (posDoc == null)
            throw new NegocioException("Dados do Pós-Doc não informados.");

        if (ValidatorUtil.isEmpty(posDoc.getVinculoAtual().getDataFim()))
            throw new NegocioException("Dados obrigatórios para a desvinculação do Pós-Doc não foram informados.");
        
        ListaMensagemNegocio lista = new ListaMensagemNegocio();

        if (autorProducaoDao.existeAutorAlgumaProducao(posDoc.getRelacionamentoPessoa().getId(), posDoc.getRelacionamentoPessoa().getSubPapel().getTipoPapel().getId(), posDoc.getPrograma().getId(), posDoc.getVinculoAtual().getDataFim()))
        	lista.addErro(MensagemValidacaoPosDoc.MSG795.mensagem);

        if (bancaExaminadoraDao.findQtdParticipacaoByCategoriaProgramaDataVerificacao(0, 0, 0, posDoc.getId(), posDoc.getVinculoAtual().getDataFim()) > 0)
        	lista.addErro(MensagemValidacaoPosDoc.MSG796.mensagem);
        
        if(!validatePeriodoConcomitanteOrientacao(posDoc)) {
        	lista.addErro(MensagemValidacaoPosDoc.MSG799.mensagem);
        }
        		
        if(!validatePeriodoConcomitanteProjeto(posDoc)) {
        	lista.addErro(MensagemValidacaoPosDoc.MSG797.mensagem);
        }
        
        if(!lista.isEmpty()) 
			throw new NegocioException(lista);

//        if (membroProjetoDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, posDoc.getId(), 0, posDoc.getVinculoAtual().getDataFim()) > 0)
//            throw new NegocioException(MensagemValidacaoPosDoc.MSG797.mensagem);
		
        if (docenteTurmaDao.findQtdParticipacaoByCategoriaPrograma(0, 0, 0, posDoc.getId(), 0, CalendarUtil.getAno(posDoc.getVinculoAtual().getDataFim()), false) > 0)
            throw new NegocioException(MensagemValidacaoPosDoc.MSG798.mensagem);
//
//        if (orientacaoDao.findQntOrientacaoByCategoriaPrograma(0, 0, posDoc.getId(), posDoc.getPrograma().getId(), posDoc.getVinculoAtual().getDataFim()) > 0)
//            throw new NegocioException(MensagemValidacaoPosDoc.MSG799.mensagem);
    }

    public void validaVinculacao(PosDoc posDoc) throws NegocioException {
        if (posDoc == null)
            throw new NegocioException("Dados do Pós-Doc não informados.");

        validaVinculacaoPosDocOutrasCategorias(posDoc);
    }

    public void validaVinculacaoPosDocOutrasCategorias(PosDoc posDoc) throws NegocioException {
        Discente discente = discenteDao.findSituacaoAtualDiscenteByIdPessoaIdProgramaIdDiscente(posDoc.getPessoa().getId(), posDoc.getPrograma().getId(), 0, null);
        if (ValidatorUtil.isNotEmpty(discente) && discente.getSituacaoAtual().isEntrada())
            throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como discente no programa.");

        List<Pair<Date, Date>> datasDocentePrograma = docenteDao.findDatasNoPrograma(0, posDoc.getPessoa().getId(), posDoc.getPrograma().getId());
        List<Pair<Date, Date>> datasParticipanteExternoPrograma = participanteExternoDao.findDatasNoPrograma(0, posDoc.getPessoa().getId(), posDoc.getPrograma().getId());
        Map<Long, List<DiscenteSituacaoCurso>> situacoes = discenteDao.findByPessoaPrograma(posDoc.getPessoa().getId(), posDoc.getPrograma().getId());
        
        for (PosDocVinculo vinculo : posDoc.getVinculos()){
	        for (Pair<Date, Date> pares : datasDocentePrograma) {
	            if (CalendarUtil.isConcomitante(pares.getFirst(), (pares.getSecond() != null ? pares.getSecond() : new Date()), 
												vinculo.getDataInicio(), (vinculo.getDataFim() != null ? vinculo.getDataFim() : new Date())))
	                throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como docente no programa no período informado.");
	        }
                
	        for (Pair<Date, Date> pares : datasParticipanteExternoPrograma) {
	            if (CalendarUtil.isConcomitante(pares.getFirst(), (pares.getSecond() != null ? pares.getSecond() : new Date()), 
	            								vinculo.getDataInicio(), (vinculo.getDataFim() != null ? vinculo.getDataFim() : new Date())))
	                throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa já está cadastrada como participante externo no programa no período informado.");
	        }
	        
	        for (Long idGrau : situacoes.keySet()){
	        	for (DiscenteSituacaoCurso sit : situacoes.get(idGrau)){
	        		if (vinculo.getDataInicio().before(sit.getData()))
	        			throw new NegocioException("Não é possível realizar o cadastro, pois essa pessoa possui algum vínculo de discência durante a data de início informada.");
	        	}
	        }
        }
    }

    public void isAutorizadoOperacao() {
        SegurancaUtil.checkTransaction(TRANSACAO, BeanUtil.getBean(InfoUsuarioBean.class).getUsuario());
    }
    
    private void validateVinculosTurmas(PosDoc posDoc, Programa programa) throws NegocioException {
		
		List<DocenteTurma> turmas = docenteTurmaDao.findDocenteTurmaProjetadoByDocente(0, posDoc.getRelacionamentoPessoa().getId(), programa.getId(), 0);
		
		for (DocenteTurma dt : turmas) {
			boolean possuiPeriodo = false;
			for (PosDocVinculo vinculo : posDoc.getVinculos()) {
				if (CalendarUtil.getAno(vinculo.getDataInicio()) <= dt.getTurma().getAno() &&
					(vinculo.getDataFim() == null || CalendarUtil.getAno(vinculo.getDataFim()) >= dt.getTurma().getAno())	) {
					
					possuiPeriodo = true;
					break;
					
				}
			}
			
			if (!possuiPeriodo)
				throw new NegocioException("O Pós-doc não pode ser desvinculado pois possui vínculo em turmas de ano posterior ao ano da desvinculação.");
		}
		
	}
    
    public boolean validatePeriodoConcomitanteProjeto(PosDoc posDoc) throws NegocioException {
    	
    	List<MembroProjeto> projetos = membroProjetoDao.findByProgramaPosDoc(posDoc.getId(), posDoc.getPrograma().getId());
		List<Pair<Date, Date>> datas = new ArrayList<>();
		
		for(PosDocVinculo vinculo : posDoc.getVinculos()) {
			datas.add(new Pair<Date, Date>(vinculo.getDataInicio(), vinculo.getDataFim()));
		}
		
		List<Pair<Date, Date>> datasValidacao = PeriodoUtil.getPeriodoContinuo(datas);
		
    	for (MembroProjeto membro : projetos) {
    		List<Boolean> temPeriodo = new ArrayList<>();
    		
    		for(Pair<Date, Date> par : datasValidacao) {
				if (((membro.getDataFim() == null && par.getSecond() != null && !par.getSecond().before(membro.getDataInicio())) 
								|| par.getSecond() == null || (membro.getDataFim()!= null && !membro.getDataFim().after(par.getSecond())))) {
					temPeriodo.add(true);							
				} else {
					temPeriodo.add(false);							
				}
			}
			
			if (!temPeriodo.contains(true))
				return false;
    	}
		return true;
	}

	public boolean validatePeriodoConcomitanteOrientacao(PosDoc posDoc) throws NegocioException {

		List<Orientacao> orientacoes = orientacaoDao.findOrientacaoByCategoriaPrograma(0, 0, posDoc.getId(), posDoc.getPrograma().getId(), null);
		List<Pair<Date, Date>> datas = new ArrayList<>();
		
		for(PosDocVinculo vinculo : posDoc.getVinculos()) {
			datas.add(new Pair<Date, Date>(vinculo.getDataInicio(), vinculo.getDataFim()));
		}
		
		List<Pair<Date, Date>> datasValidacao = PeriodoUtil.getPeriodoContinuo(datas);
		
		for (Orientacao orientacao : orientacoes) {
			List<Boolean> temPeriodo = new ArrayList<>();
			
			for(Pair<Date, Date> par : datasValidacao) {
				if (!par.getFirst().after(orientacao.getInicio()) && 
						(		(orientacao.getFim() == null && par.getSecond() != null && !par.getSecond().before(orientacao.getInicio())) 
								|| par.getSecond() == null || ( orientacao.getFim() != null && !orientacao.getFim().after(par.getSecond())))) {
					temPeriodo.add(true);					
				} else {
					temPeriodo.add(false);
				}
			}
			
			if (!temPeriodo.contains(true))
				return false;
		}
			return true;
	}

}