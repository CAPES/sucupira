package br.gov.capes.sucupira.coletaonline.validador;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.componente.ComponenteFormulario;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteIesDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoRelevanteDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AutorProducao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteIes;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoProducao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;

@Named
public class ProducaoValidador {
	
	@Inject
	private TrabalhoConclusaoProducaoDao trabalhoDao;
	
	@Inject
	private ComponenteFormulario compFormulario;
	
	@Inject
	private DocenteDao docenteDao;
	
	@Inject
	private DiscenteDao discenteDao;
	
	@Inject
	private DiscenteIesDao discenteIesDao;
	
	@Inject
	private ParticipanteExternoDao participanteDao;
	
	@Inject
	private RelacionamentoPessoaDao relacionamentoDao;
	
	@Inject
	private PosDocDao posDocDao;
	
	@Inject
	private EgressoDao egressoDao;
	
	@Inject
	private ProducaoRelevanteDao producaoRelevanteDao;
	
	@Inject
	private TrabalhoConclusaoProducaoDao tccDao;
	
	public void validaCadastro(Producao obj, AutorProducao autor, int anoPublicacao, FormularioProducao formulario) throws NegocioException {
		validaDadosGerais(obj, anoPublicacao);
		validaDetalhamento(obj, formulario);
	}
	
	public void validaDadosGerais(Producao obj, int anoPublicacao) throws NegocioException {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getInstituicaoEnsino(), "Instituição de Ensino", lista);
		ValidatorUtil.validateRequired(obj.getNome(), "Título", lista);
		ValidatorUtil.validateRequired(anoPublicacao, "Ano da Publicação", lista);
		
		if(ValidatorUtil.isEmpty(obj.getAutores()))
			lista.addErro("É necessário informar no mínimo um autor para o cadastro da produção.");
		else {
		
			boolean possuiAutorComCategoria = false;
			for (AutorProducao autor : obj.getAutores()) {
				if (autor.getRelacionamento() != null)
					possuiAutorComCategoria = true;
			}
			if (!possuiAutorComCategoria)
				lista.addErro("Associe pelo menos um autor que tenha vínculo com o Programa.");
		}
		
		if (anoPublicacao > 0 && ValidatorUtil.isNotEmpty(obj.getTrabalhosAssociados())) {
			for (TrabalhoConclusaoProducao tcp : obj.getTrabalhosAssociados()) {
				if (tcp.getTrabalhoConclusao().getProducao().getAno() > anoPublicacao) {
					lista.addErro("Não é possível associar um trabalho de conclusão de ano posterior ao ano da produção intelectual.");
					return;
				} else if (tcp.getTrabalhoConclusao().getProducao().getAno() < anoPublicacao) {
					
					boolean isTrabalhoColetado = trabalhoDao.isTrabalhoConclusaoColetado(tcp.getTrabalhoConclusao().getId());
					
					if(!isTrabalhoColetado) {
						Calendar anoProducao = Calendar.getInstance();
						anoProducao.setTime(tcp.getTrabalhoConclusao().getProducao().getDataProducao());
						lista.addErro("Não é possível associar o trabalho de conclusão " + tcp.getTrabalhoConclusao().getProducao().getNome() +  " à produção, pois ele não fez parte da coleta do ano base " + anoProducao.get(Calendar.YEAR) + ".");
						return;
					}
					
				}
			}
		}
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}

	public void validaDetalhamento(Producao obj, FormularioProducao formulario) throws NegocioException {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getTipo(), "Tipo de Produção", lista);
		ValidatorUtil.validateRequired(obj.getSubtipo(), "Subtipo de Produção", lista);
		
		if(!ValidatorUtil.isEmpty(obj.getTipo()) && !ValidatorUtil.isEmpty(obj.getSubtipo())){
			if(formulario == null || formulario.getId() == 0){
				lista.addErro("Não existe nenhum formulário de detalhamento da produção cadastrado para o tipo e subtipo informados, favor entrar em contato com CAPES para verificação.");
			}
		}
		
		compFormulario.validate(formulario, lista,-1);
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
		
	}
	
	public void validaFormularioProducao(FormularioProducao formulario) throws NegocioException {
		ListaMensagens lista = new ListaMensagens();
		
		compFormulario.validate(formulario, lista,-1);
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
		
	}

	public void validaProgramaAtual(Programa programa) throws NegocioException {
		if(ValidatorUtil.isEmpty(programa)) {
			throw new NegocioException("A operação realizada necessita de um Programa de Pós-Graduação associado ao usuário logado. Por favor, reinicie a operação.");
		}
	}
	
	public void validaAddAutor(AutorProducao autor, Producao obj, Programa programa, int anoPublicacao, ArvoreAreaConhecimento arvore) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(autor.getCategoria() == null || autor.getCategoria().getId() == 0) {			
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Categoria");
		}
		
		if(autor.getCategoria() != null && !autor.getCategoria().isSemCategoria() && ValidatorUtil.isEmpty(autor.getRelacionamento())) {
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome do Autor");
		}
		
		if(autor.getCategoria().isDocente()){
			Docente doc = docenteDao.findByPrimaryKey(Docente.class, autor.getRelacionamento().getId());
			
			if(doc == null){
				throw new NegocioException("O docente escolhido não existe, por favor selecione novamente.");
			}
			
			autor.setRelacionamento(doc.getRelacionamentoPessoa());
		} else if(autor.getCategoria().isParticipanteExterno()){
			ParticipanteProgramaIes p = participanteDao.findByPrimaryKey(ParticipanteProgramaIes.class, autor.getRelacionamento().getId());
			
			if(p == null){
				throw new NegocioException("O Participante Externo escolhido não existe, por favor selecione novamente.");
			}
			
			if(p != null && p.getRelacionamentoPessoa() != null)
					autor.setRelacionamento(p.getRelacionamentoPessoa());
			
		}else if(autor.getCategoria().isDiscente()){
			if (!programa.isRede()) {
                Discente d = discenteDao.findByPrimaryKey(Discente.class, autor.getRelacionamento().getId());

                if(d == null){
                	throw new NegocioException("O Discente escolhido não existe, por favor selecione novamente.");
                }

                if(d != null && d.getRelacionamentoPessoa() != null)
                        autor.setRelacionamento(d.getRelacionamentoPessoa());

            } else {
            	Discente d = discenteDao.findByPrimaryKey(Discente.class, autor.getRelacionamento().getId());
            	
            	if(ValidatorUtil.isEmpty(d)){
                	throw new NegocioException("O Discente escolhido não existe, por favor selecione novamente.");
                }
            	
            	List<DiscenteIes> dIes = discenteIesDao.
            			findByFields(DiscenteIes.class, new String[]{"discente.id","instituicaoEnsino.id"}, 
            					new Object[]{autor.getRelacionamento().getId(),d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId()});

                if(dIes.get(0) != null && dIes.get(0).getRelacionamento() != null)
                    autor.setRelacionamento(dIes.get(0).getRelacionamento());
            }				
            
			autor.setRelacionamento(relacionamentoDao.findByPrimaryKey(RelacionamentoPessoa.class,autor.getRelacionamento().getId()));
			
		} else if (autor.getCategoria().isPosDoc()) {
		    PosDoc posDoc = posDocDao.findByPrimaryKey(PosDoc.class, autor.getRelacionamento().getId());

		    if (ValidatorUtil.isEmpty(posDoc)) {
		    	throw new NegocioException(" O Pós-Doc escolhido não existe, por favor selecione novamente.");
            }

            if (ValidatorUtil.isNotEmpty(posDoc.getRelacionamentoPessoa()))
                autor.setRelacionamento(posDoc.getRelacionamentoPessoa());

            autor.setRelacionamento(relacionamentoDao.findByPrimaryKey(RelacionamentoPessoa.class,autor.getRelacionamento().getId()));

        } else if (autor.getCategoria().isEgresso()) {

            validaConformidadeInicioEgresso(autor.getRelacionamento().getId(), obj, anoPublicacao);

            Egresso egresso = egressoDao.findByPrimaryKey(Egresso.class, autor.getRelacionamento().getId());

            if (ValidatorUtil.isEmpty(egresso)) {
            	throw new NegocioException(" O Egresso escolhido não existe, por favor selecione novamente.");
            }

            if (ValidatorUtil.isNotEmpty(egresso.getRelacionamentoPessoa()))
                autor.setRelacionamento(egresso.getRelacionamentoPessoa());

            autor.setRelacionamento(relacionamentoDao.findByPrimaryKey(RelacionamentoPessoa.class,autor.getRelacionamento().getId()));

        } else if(autor.getCategoria().isTodos()){
			
			if(!ValidatorUtil.isEmpty(autor.getRelacionamento())) {
				RelacionamentoPessoa rel = relacionamentoDao.findByPrimaryKey(RelacionamentoPessoa.class,autor.getRelacionamento().getId());
				
				if(rel == null){
					throw new NegocioException("O Autor escolhido não existe, por favor selecione novamente.");
				}
				
				autor.setRelacionamento(rel);
			}
			
		} else if(autor.getCategoria().isSemCategoria()) {
			
			autor.setAreaConhecimento(arvore.getAreaSelecionada());
			
			validaCadastroSemRelacionamento(autor);
							
		}
		
		for(AutorProducao a : obj.getAutores()){
			if( ( !ValidatorUtil.isEmpty(a.getRelacionamento()) && !ValidatorUtil.isEmpty(autor.getRelacionamento()) &&  a.getRelacionamento().getId() == autor.getRelacionamento().getId() ) ){
				lista.addErro("Este autor já foi associado à produção intelectual.");
				break;
			}
		}
			
		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	private void validaConformidadeInicioEgresso(Long idEgresso, Producao obj, int anoPublicacao) throws NegocioException {
		Date dataProducao = obj.getDataProducao() != null ? obj.getDataProducao() : CalendarUtil.criarData(1,1,anoPublicacao);
		
		List<Long> idsEgresso = new ArrayList<Long>();
		idsEgresso.add(idEgresso);
		
		Map<Long, Date> mapaEgressoDataTitulacao = egressoDao.findMapIdEgressoDataTitulacao(idsEgresso);
		Date dataTitulacaoEgresso = mapaEgressoDataTitulacao.get(idEgresso);
		
		if (dataTitulacaoEgresso == null) {
			throw new NegocioException("Não foi encontrada uma data de titulação para o egresso.");
		} else if(CalendarUtil.getAno(dataTitulacaoEgresso) > CalendarUtil.getAno(dataProducao)) {
			throw new NegocioException("A data de titulação do egresso deve ser anterior à data de início da produção intelectual.");
		}
    }
	
	private void validaCadastroSemRelacionamento(AutorProducao autor) throws NegocioException {		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(autor.getNome(), "Nome", lista);
		ValidatorUtil.validateRequired(autor.getNomeAbntAutor(), "Abreviatura", lista);
		ValidatorUtil.validateRequired(autor.getPais(), "Nacionalidade", lista);
		ValidatorUtil.validateRequired(autor.getNaturezaAtuacao(), "Natureza da Atuação", lista);
		ValidatorUtil.validateRequired(autor.getAreaConhecimento(), "Área de Conhecimento", lista);
		
		if(!lista.isEmpty()) {
			throw new NegocioException(lista);
		}		
	}
	
	public void validaAutoresProducao(Producao producao, boolean saveAutores) throws NegocioException {
		
		if(saveAutores && ValidatorUtil.isNotEmpty(producao.getAutores())){
			
			HashSet<Long> idsRelAdicionados = new HashSet<Long>();
			HashSet<Long> idsRelDocente = new HashSet<Long>();
			HashSet<Long> idsRelDiscentes = new HashSet<Long>();
			HashSet<Long> idsRelParticipantes = new HashSet<Long>();
			HashSet<Long> idsPosDocs = new HashSet<>();
			HashSet<Long> idsEgressos = new HashSet<>();
			
			for(AutorProducao a : producao.getAutores()){				
				if(ValidatorUtil.isNotEmpty(a.getRelacionamento())) {	
					
					if(!idsRelAdicionados.add(a.getRelacionamento().getId()))
						throw new NegocioException("O autor " + a.getPessoa().getNmPessoa() + " foi adicionado à produção mais de uma vez.");
					
					if(a.getRelacionamento().isParticipanteExterno())
						idsRelParticipantes.add(a.getRelacionamento().getId());
					else if(a.getRelacionamento().isDocente())
						idsRelDocente.add(a.getRelacionamento().getId());
					else if (a.getRelacionamento().isDiscente())
						idsRelDiscentes.add(a.getRelacionamento().getId());
					else if (a.getRelacionamento().isPosDoc())
						idsPosDocs.add(a.getRelacionamento().getId());
					else if (a.getRelacionamento().isEgresso())
						idsEgressos.add(a.getRelacionamento().getId());
				} else {
					ListaMensagens lista = new ListaMensagens();
						
					ValidatorUtil.validateRequired(a.getNome(), "Nome", lista);
					ValidatorUtil.validateRequired(a.getNomeAbntAutor(), "Abreviatura", lista);
					ValidatorUtil.validateRequired(a.getPais(), "Nacionalidade", lista);
					ValidatorUtil.validateRequired(a.getAreaConhecimento(), "Área de Conhecimento", lista);
					ValidatorUtil.validateRequired(a.getNaturezaAtuacao(), "Natureza da Atuação", lista);
					
					if (!lista.isEmpty())
						throw new NegocioException("O autor de ordem "+a.getNumeroOrdem()+" possui dados cadastrais incompletos.");
				}
			}
			
			validarRelacionamentosPrograma(producao.getPrograma().getId(), idsRelDocente, idsRelDiscentes, idsRelParticipantes, idsPosDocs, idsEgressos, CalendarUtil.getAno(producao.getDataProducao()));
		}
	}

	private void validarRelacionamentosPrograma(long idPrograma, HashSet<Long> idsRelacionamentoDocente, HashSet<Long> idsRelacionamentoDiscentes,
			HashSet<Long> idsRelacionamentoParticipantes, HashSet<Long> idsRelacionamentoPosDocs, HashSet<Long> idsRelacionamentoEgressos, Integer ano) throws NegocioException {
		
		if(ValidatorUtil.isNotEmpty(idsRelacionamentoDocente)){
			Map<Long, Docente> docentes = docenteDao.findDocentesByRelacionamentoPrograma(idsRelacionamentoDocente, idPrograma, ano);
			if(docentes.size() != idsRelacionamentoDocente.size())
				throw new NegocioException("Foi encontrada uma inconsistência na lista de participantes docentes. Por favor, entre em contato com a CAPES para reportar este problema.");
		}
		
		if(ValidatorUtil.isNotEmpty(idsRelacionamentoDiscentes)){
			Map<Long, Discente> discentes = discenteDao.findByRelacionamentoPrograma(idsRelacionamentoDiscentes, idPrograma, ano);
			if(discentes.size() < idsRelacionamentoDiscentes.size())
				throw new NegocioException("Foi encontrada uma inconsistência na lista de participantes discentes. Por favor, entre em contato com a CAPES para reportar este problema.");
		}
		
		if(ValidatorUtil.isNotEmpty(idsRelacionamentoParticipantes)){
			Map<Long, ParticipanteProgramaIes> participantes = participanteDao.findByRelacionamentoPrograma(idsRelacionamentoParticipantes, idPrograma, ano);
			
			if(participantes.size() != idsRelacionamentoParticipantes.size())
				throw new NegocioException("Foi encontrada uma inconsistência na lista de participantes externos. Por favor, entre em contato com a CAPES para reportar este problema.");
		}
		if (ValidatorUtil.isNotEmpty(idsRelacionamentoPosDocs)) {
			Map<Long, PosDoc> posDocs = posDocDao.findByRelacionamentoPrograma(idsRelacionamentoPosDocs, idPrograma, ano);

			if(posDocs.size() != idsRelacionamentoPosDocs.size())
				throw new NegocioException("Foi encontrada uma inconsistência na lista de participantes Pós-Doc. Por favor, entre em contato com a CAPES para reportar este problema.");
		}
		if (ValidatorUtil.isNotEmpty(idsRelacionamentoEgressos)) {
			Map<Long, Egresso> egressos = egressoDao.findByRelacionamentoPrograma(idsRelacionamentoEgressos, idPrograma, ano);

			if(egressos.size() != idsRelacionamentoEgressos.size())
				throw new NegocioException("Foi encontrada uma inconsistência na lista de participantes egressos. Por favor, entre em contato com a CAPES para reportar este problema.");
		}
		
	}
	
	public void validaRemoverProducao(Producao producao, boolean isImportacao) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (ValidatorUtil.isEmpty(producao)){
			lista.addErro("A produção selecionada já foi removida anteriormente ou não se encontra em nossos registros.");
		}else{
			if(producaoRelevanteDao.isProducaoRelevante(producao.getId())) {
				lista.addErro("Esta produção está na lista de produções relevantes do programa.");
			}
			
			List<TrabalhoConclusao> tccs = tccDao.findTrabalhoConclusaoAssociadoProducaoByProducao(producao.getId());
			
			if (!tccs.isEmpty() && !isImportacao){
				StringBuilder builder = new StringBuilder();
				for (TrabalhoConclusao tcc : tccs){
					builder.append("'"+tcc.getProducao().getNome()+"', ");
				}
				builder.deleteCharAt(builder.lastIndexOf(","));
				builder.append(".");
				lista.addErro(" Não é possível remover a produção, pois encontra-se associada ao(s) trabalho(s) de conclusão: " + builder.toString());
			}
			
		}
		
		if(!lista.isEmpty()){
			throw new NegocioException(lista);
		}
	}

}
