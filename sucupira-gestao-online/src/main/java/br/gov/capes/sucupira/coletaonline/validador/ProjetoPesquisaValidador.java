package br.gov.capes.sucupira.coletaonline.validador;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.FinanciadorProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.HistoricoProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoLinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.jsf.ColetaHelper;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

public class ProjetoPesquisaValidador {
	
	@Inject
	private ColetaHelper coletaHelper;
	
	@Inject
    private EgressoDao egressoDao;
	
	@Inject
	private TrabalhoConclusaoDao tccDao;
	
	@Inject
	private ProducaoDao producaoDao;
	
	public void validaDadosObrigatorios(ProjetoPesquisa obj, boolean isAlterar, Programa programa) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(!isAlterar && programa.getSituacaoPrograma().getTipoSituacao().isEmDesativacao()) {
			lista.addErro("Não é possível cadastrar um projeto de pesquisa para um programa com situação em desativação.");
		}
		
		if(ValidatorUtil.isEmpty(obj.getNome())) {
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome");
		}
		
		if(ValidatorUtil.isEmpty(obj.getDescricao())) {
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Descrição");	
		}
		
		if(ValidatorUtil.isEmpty(obj.getDataInicio())) {
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data de Início do Projeto");	
		}
		
		if(ValidatorUtil.isEmpty(obj.getNatureza())) {
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Natureza do Projeto");
		}
		
		if(ValidatorUtil.isEmpty(obj.getSituacao())) {
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Situação do Projeto");
		}
		
		if(ValidatorUtil.isEmpty(obj.getHistoricoLinha())) {
			lista.addErro("É necessário que o projeto tenha pelo menos uma linha de pesquisa/área de concentração.");
		}
		
		if(ValidatorUtil.isEmpty(obj.getMembros())) {
			lista.addErro("O projeto de pesquisa não possui membros associados.");
		}
		
		if(!ValidatorUtil.validateMaxCaracteres(obj.getNome(), 255, "Nome", null))
			lista.addErro(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Nome", 255);
		
		if(!ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 10000, "Descrição", null))
			lista.addErro(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Descrição", 10000);
		
		if(!ValidatorUtil.validaDataMaiorDataAtual(obj.getDataInicio(), "Data de Início do Projeto", null))
			lista.addErro(MensagensArquitetura.DATA_INFORMADA_MAIOR_DATA_ATUAL, "Data de Início do Projeto");
		
		ValidatorUtil.validaOrdemTemporal(obj.getDataInicio(), obj.getDataFim(), false, "Fim do vínculo", lista);

		if(obj.getId() > 0)
			validateHistorico(obj.getHistorico(), lista);

		validateMembros(obj, lista);
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}

	public void validaCadastro(ProjetoPesquisa projeto) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		for(HistoricoProjetoPesquisa  h: projeto.getHistorico()) {
			if(!h.getSituacao().isEmAndamento() && !ValidatorUtil.validaOrdemTemporalDatas(projeto.getDataInicio(), h.getDataSituacao(), false, "", null)){
				lista.addErro("A data início do projeto deve ser a data base de todas as situações já passadas pelo projeto.");
			}
		}
		
		if(projeto.getId() == 0 && projeto.getPrograma().getSituacaoPrograma().getTipoSituacao().isEmDesativacaoOuDesativado())
			lista.addErro("Não é possível cadastrar um projeto de pesquisa para um programa com situação desativado ou em desativação.");
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
		
		validateHistoricoLinhaPesquisa(projeto);
		
		validateMembrosProjeto(projeto);
		
		validateFinanciadoresProjeto(projeto);
		
	}
	
	private void validateHistoricoLinhaPesquisa(ProjetoPesquisa projeto) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(projeto.getHistoricoLinha())){
			lista.addErro("É necessário que o projeto tenha pelo menos uma linha de pesquisa/área de concentração.");
		}else{
			
			Date dataAtual = new Date();
			Date dataInicioProjeto = projeto.getDataInicio();
			HistoricoProjetoPesquisa ultimaSituacao = projeto.getHistorico().get(projeto.getHistorico().size()-1);
			Date dataFimProjeto = ultimaSituacao.getSituacao().isInativo() ? ultimaSituacao.getDataSituacao() : null;
			
			ProjetoLinhaPesquisa ultimaPlp = null;
			
			for(ProjetoLinhaPesquisa projetoLinhaPesquisa : projeto.getHistoricoLinha()){
				
				LinhaPesquisa linha = projetoLinhaPesquisa.getLinhaPesquisa();
				
				if(!CalendarUtil.isOrdemTemporal(projetoLinhaPesquisa.getDataInicio(), dataAtual, true)){
					lista.addErro("O início da vigência da linha de pesquisa/área de concentração no projeto deve ser anterior ou igual a data atual.");
				}
				if(!PeriodoUtil.isDataContidoPeriodoDescartandoHoras(projetoLinhaPesquisa.getDataInicio(), dataInicioProjeto, dataFimProjeto)){
					lista.addErro(String.format("A data de início da linha de pesquisa/área de concentração %s deve ser igual ou posterior à data de início do projeto", 
															 linha.getNomeLinhaArea()));
				}
				if(!PeriodoUtil.isDataContidoPeriodoDescartandoHoras(projetoLinhaPesquisa.getDataInicio(), linha.getDhInicio(), linha.getDhFim())){
					lista.addErro(String.format("A linha de pesquisa/área de concentração %s deve respeitar sua vigência no programa que é de %s a %s.", 
							 linha.getNomeLinhaArea(),
							 StringUtil.formataData(linha.getDhInicio()),
							 StringUtil.formataData(linha.getDhFim(), "-")));
				}
			
				ultimaPlp = projetoLinhaPesquisa;
			}
			
			if(ultimaPlp.getLinhaPesquisa().getDhFim() != null){
				if(dataFimProjeto == null || !CalendarUtil.isOrdemTemporal(dataFimProjeto, ultimaPlp.getLinhaPesquisa().getDhFim(), true)){
					lista.addErro(String.format("A última linha de pesquisa/área de concentração (%s - %s) associada ao projeto foi finalizada no dia %s. É necessário adicionar uma nova linha ou finalizar o projeto até esta data.", 
							   ultimaPlp.getLinhaPesquisa().getNome(),
							   ultimaPlp.getLinhaPesquisa().getNomeArea(),
							   StringUtil.formataData(ultimaPlp.getLinhaPesquisa().getDhFim())));
				}
			}
			
		}
		
		if(!lista.isEmpty()){
			throw new NegocioException(lista);
		}
	}
	
	private void validateMembrosProjeto(ProjetoPesquisa projeto) throws NegocioException {
		
		ListaMensagens listaMembros = new ListaMensagens();

		List<Pair<Date, Date>> datasMembrosResponsaveis = new ArrayList<Pair<Date,Date>>();
		HashMap<Pessoa, ArrayList<Pair<Date,Date>>> mapDatasPessoa = new HashMap<Pessoa, ArrayList<Pair<Date,Date>>>();
		HistoricoProjetoPesquisa ultimaSituacao = null;

		if(ValidatorUtil.isNotEmpty(projeto.getHistorico()))
			ultimaSituacao = projeto.getHistorico().get(projeto.getHistorico().size()-1);
		
		for(MembroProjeto m : projeto.getMembros()){
			
			if(m.isResponsavelProjeto())
				datasMembrosResponsaveis.add(new Pair<Date, Date>(m.getDataInicio(), m.getDataFim()));
			
			if(!mapDatasPessoa.containsKey(m.getRelacionamento().getPessoa()))
				mapDatasPessoa.put(m.getRelacionamento().getPessoa(), new ArrayList<Pair<Date, Date>>());
			
			mapDatasPessoa.get(m.getRelacionamento().getPessoa()).add(new Pair<Date, Date>(m.getDataInicio(), m.getDataFim()));

			
			if(!coletaHelper.isPeriodoContidoVigenciaPrograma(m.getIPessoaCategoriaMembro(), m.getDataInicio(), m.getDataFim())){
				listaMembros.addErro(	"A vigência do(a) " +
										m.getDescricaoCategoria().toLowerCase() + " " +
										m.getPessoa().getNmPessoa() +
										" no projeto de pesquisa(" +
										StringUtil.formataData(m.getDataInicio()) + " a " + (ValidatorUtil.isEmpty(m.getDataFim()) ? "-" : StringUtil.formataData(m.getDataFim())) +
										") deve estar compreendida no período de seu registro no programa. " +
										"Caso a vigência não seja contínua, o(a) " +
										m.getDescricaoCategoria().toLowerCase() +
										" será considerado(a) inativo(a) durante este período que estiver em aberto.");
			}

            if (m.getIPessoaCategoriaMembro() instanceof Egresso){
                List<Long> idsEgresso = new ArrayList<Long>();
                idsEgresso.add(m.getIPessoaCategoriaMembro().getId());
                Map<Long, Date> mapaEgressoDataTitulacao = egressoDao.findMapIdEgressoDataTitulacao(idsEgresso);
                Date dataTitulacaoEgresso = mapaEgressoDataTitulacao.get(m.getIPessoaCategoriaMembro().getId());
                Date dataTitulacaoMaisUm = CalendarUtil.incrementarDias(dataTitulacaoEgresso,1);
                
                if (m.getDataInicio().before(dataTitulacaoMaisUm)) {
                	String erro = "O período da participação do egresso " + m.getPessoa().getNmPessoa() + " no projeto de pesquisa (" + CalendarUtil.format(m.getDataInicio(), "dd/MM/yyyy");
                	if (ValidatorUtil.isNotEmpty(m.getDataFim()))
                		erro += " a " + CalendarUtil.format(m.getDataFim(), "dd/MM/yyyy");
                	erro+= ") deve ser posterior à sua titulação como discente no programa.";
                	listaMembros.addErro(erro);
                }
            }
			
			if(ultimaSituacao != null && ultimaSituacao.getSituacao().isInativo()){
				if(!CalendarUtil.isOrdemTemporal(m.getDataInicio(), ultimaSituacao.getDataSituacao(), true))
					listaMembros.addErro(m.getPessoa().getNmPessoa()+" : início do vínculo deve ser igual ou anterior à data de inativação do projeto "+CalendarUtil.formatDate(ultimaSituacao.getDataSituacao())+".");
			}
		}
		
		ValidatorUtil.validaDatasConcomitantes(datasMembrosResponsaveis, "Os membros responsáveis não podem ter períodos de vigência concomitantes.", listaMembros);
		for(Pessoa pessoaMembro : mapDatasPessoa.keySet())
			ValidatorUtil.validaDatasConcomitantes(mapDatasPessoa.get(pessoaMembro), pessoaMembro.getNmPessoa()+" : não pode haver período de vigência concomitante para a mesma pessoa.", listaMembros);
		
		if(!listaMembros.isEmpty())
			throw new NegocioException(listaMembros);
	}

	private void validateFinanciadoresProjeto(ProjetoPesquisa projeto) throws NegocioException {
	
		HistoricoProjetoPesquisa ultimaSituacao = null;
		if(ValidatorUtil.isNotEmpty(projeto.getHistorico()))
			ultimaSituacao = projeto.getHistorico().get(projeto.getHistorico().size()-1);
		
		if(ValidatorUtil.isNotEmpty(projeto.getFinanciadores())){
			for(FinanciadorProjeto fp : projeto.getFinanciadores()){
				if(ValidatorUtil.isEmpty(fp.getDataInicio())){
					throw new NegocioException("O financiamento deve possuir uma data de início.");
				}else if(!CalendarUtil.isOrdemTemporal(projeto.getDataInicio(), fp.getDataInicio(), true))
					throw new NegocioException("A data de início do financiamento deve ser maior ou igual à data de início do projeto de pesquisa.");
				if(ultimaSituacao != null && ultimaSituacao.getSituacao().isInativo()){
					if (ValidatorUtil.isEmpty(fp.getDataFim()) || !CalendarUtil.isOrdemTemporal(fp.getDataFim(), ultimaSituacao.getDataSituacao(), true))
						throw new NegocioException("Um ou mais financiadores associados possuem data de fim em aberto ou posterior a data de desativação/conclusão do projeto de pesquisa.");
				}
			}
		}
	
	}
	
	private void validateHistorico(List<HistoricoProjetoPesquisa> listaHistorico, ListaMensagemNegocio lista){
		if(ValidatorUtil.validateRequired(listaHistorico, null, "Situações")){
			for(HistoricoProjetoPesquisa h : listaHistorico){
				if(ValidatorUtil.isEmpty(h.getDataSituacao())){
					lista.addErro("É necessário que todas as situações do projeto estejam com suas datas preenchidas.");
					break;
				}
			}
		}
	}
	
	private void validateMembros(ProjetoPesquisa obj, ListaMensagemNegocio lista) {
		boolean respAtivo = false;
		for(MembroProjeto mp : obj.getMembros()) {
			if(mp.isResponsavelProjeto()) {
				if(mp.getDataFim() == null || mp.getDataFim().after(new Date())) {
					respAtivo = true;
					break;
				}
			}
		}
		
		boolean emAndamento = obj.getId() == 0 || obj.getHistorico().get(obj.getHistorico().size()-1).getSituacao().isEmAndamento(); 
		if(emAndamento && !respAtivo)
			lista.addErro("É necessário informar um responsável ativo para o projeto de pesquisa.");

		if(ValidatorUtil.validateRequired(obj.getMembros(), null, "O projeto de pesquisa não possui membros associados.")){
			for(MembroProjeto m : obj.getMembros()){			
				validaMembro(m, lista, obj);
			}		
		}
	}
	
	private void validaMembro(MembroProjeto membro, ListaMensagemNegocio lista, ProjetoPesquisa obj) {
		if(ValidatorUtil.isEmpty(membro.getRelacionamento()))
			lista.addErro("O(s) membro(s) do projeto de pesquisa não foi(ram) inserido(s) de forma correta pelo sistema. Por favor, reinicie os procedimentos.");
		
		if(ValidatorUtil.isEmpty(membro.getDataInicio()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Início do Vínculo");
		
		if(membro.getDataInicio().before(obj.getDataInicio()))
			lista.addErro("A data de início do membro do projeto deve ser posterior à data de início do projeto.");
		
		if(!ValidatorUtil.validaDataMaiorDataAtual(membro.getDataInicio(), "Início do Vínculo", null))
			lista.addErro(MensagensArquitetura.DATA_INFORMADA_MAIOR_DATA_ATUAL, "Início do Vínculo");
		
		if(ValidatorUtil.isNotEmpty(membro.getDataFim()) && !ValidatorUtil.validaDataMaiorDataAtual(membro.getDataFim(), "Fim do vínculo do membro do projeto", null))
			lista.addErro(MensagensArquitetura.DATA_INFORMADA_MAIOR_DATA_ATUAL, "Fim do vínculo do membro do projeto");
		
		ValidatorUtil.validaOrdemTemporal(membro.getDataInicio(), membro.getDataFim(), true, "Data fim", lista);
		
		if(membro.isResponsavelProjeto() && membro.getCategoria().isDiscente())
			lista.addErro("Apenas docentes e participantes externos podem ser responsáveis pelo projeto.");

	}

	public ListaMensagemNegocio validaAddMembro(MembroProjeto membro, ProjetoPesquisa obj) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(membro.getCategoria())) {			
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Categoria");
		}
		
		if(ValidatorUtil.isEmpty(membro.getIdPessoaCategoriaProgramaSelecionada())) {			
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome do Membro");
		}
		
		if(ValidatorUtil.isEmpty(membro.getDataInicio())) {			
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Início do Vínculo");
		}
		
		if(lista.isEmpty()){
			validaMembro(membro, lista, obj);
			
			List<Pair<Date, Date>> datasMembro = new ArrayList<Pair<Date,Date>>();
			datasMembro.add(new Pair<Date, Date>(membro.getDataInicio(), membro.getDataFim()));
			
			for(MembroProjeto m : obj.getMembros()){
				if(m.getRelacionamento().getPessoa().getId() == membro.getRelacionamento().getPessoa().getId()){
					if(m.getDataInicio() != null){
						datasMembro.add(new Pair<Date, Date>(m.getDataInicio(), m.getDataFim()));
					}
				}
			}
			
			if(ValidatorUtil.validaDatasConcomitantes(datasMembro, "", null))
				lista.addErro(membro.getPessoa().getNmPessoa() + " : não pode haver período de vigência concomitante para a mesma pessoa.");
		}
		
		return lista;
		
	}

	public ListaMensagemNegocio validaAddFinanciador(FinanciadorProjeto financiador, ProjetoPesquisa obj) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(financiador.getNatureza()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Natureza do Financiamento");
		
		if(ValidatorUtil.isEmpty(financiador.getProgramaFinanciador()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome do Financiador");
		
		if(ValidatorUtil.isEmpty(financiador.getDataInicio()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data de Início");
		
		if(ValidatorUtil.isEmpty(obj.getDataInicio()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data de Início do projeto de pesquisa");
		
		if(!ValidatorUtil.validaDataMaiorDataAtual(financiador.getDataInicio(), "Data de Início", null))
			lista.addErro(MensagensArquitetura.DATA_INFORMADA_MAIOR_DATA_ATUAL, "Data de Início");
		
		ValidatorUtil.validaOrdemTemporal(financiador.getDataInicio(), financiador.getDataFim(), true, "Data de início", lista);
		
		if(!ValidatorUtil.validaOrdemTemporal(obj.getDataInicio(), financiador.getDataInicio(), true, "", null))
			lista.addErro("A data de início do financiamento deve ser maior ou igual à data de início do projeto de pesquisa.");

		for(FinanciadorProjeto f : obj.getFinanciadores()){
			if(f.getProgramaFinanciador().getId() == financiador.getProgramaFinanciador().getId() && f.getNatureza().getId() == financiador.getNatureza().getId() && f != financiador){
				lista.addErro("Este financiador já foi associado ao projeto de pesquisa.");
				break;
			}
		}
		
		return lista;
		
	}

	public void validaAddSituacao(HistoricoProjetoPesquisa historicoSituacao, ProjetoPesquisa obj) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(historicoSituacao.getSituacao()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Situação");
		
		if(ValidatorUtil.isEmpty(historicoSituacao.getSituacao()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data da Situação");
		
		if(!ValidatorUtil.validaOrdemTemporalDatas(obj.getDataInicio(), historicoSituacao.getDataSituacao(), true, 
				"A data da alteração da situação deve ser posterior ou igual à data de início do projeto.", false, null))
			lista.addErro("A data da alteração da situação deve ser posterior ou igual à data de início do projeto.");
		
		HashSet<String> mensagensErro = new HashSet<String>();
		for(HistoricoProjetoPesquisa h : obj.getHistorico()) {
			if(!CalendarUtil.isOrdemTemporal(h.getDataSituacao(), historicoSituacao.getDataSituacao(), false))
				mensagensErro.add("A situação sendo inserida deve ter data posterior à ultima situação do projeto.");
			if(ValidatorUtil.isEmpty(h.getDataSituacao()))
				mensagensErro.add("Para que seja possível inserir uma nova situação, é necessário que todas as situações anteriores tenham suas datas preenchidas.");
		}
		
		for(String s : mensagensErro)
			 lista.addErro(s);
		
		HistoricoProjetoPesquisa ultimaSituacao = obj.getHistorico().get(obj.getHistorico().size()-1);
		if(ultimaSituacao.getSituacao().getId() == historicoSituacao.getSituacao().getId()) {
			lista.addErro("Não é permitida a inserção consecutiva de duas situações do mesmo tipo.");				
		}
		
		if(!lista.isEmpty()){
			throw new NegocioException(lista);
		}
		
	}

	public ListaMensagemNegocio validaAddLinhaPesquisa(ProjetoPesquisa obj, ProjetoLinhaPesquisa projetoLinhaPesquisa) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(projetoLinhaPesquisa.getLinhaPesquisa()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Linha de Pesquisa");
		
		if(ValidatorUtil.isEmpty(projetoLinhaPesquisa.getDataInicio()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Início da Vigência");
		
		
		if(ValidatorUtil.isNotEmpty(projetoLinhaPesquisa.getDataInicio())){
			if(obj.getDataInicio() != null){
				if(obj.getDataInicio().after(projetoLinhaPesquisa.getDataInicio())){
					lista.addErro("O início da vigência da linha de pesquisa/área de concentração deve ser posterior ou igual à data de início do projeto.");
				}
			}
			
			if(!CalendarUtil.isOrdemTemporal(projetoLinhaPesquisa.getDataInicio(), new Date(), true)){
				lista.addErro("O início da vigência da linha de pesquisa/área de concentração deve ser anterior ou igual a data atual.");
			}
			
			if (ValidatorUtil.isNotEmpty(obj.getHistoricoLinha())){
				TreeSet<ProjetoLinhaPesquisa> tree = new TreeSet<>(obj.getHistoricoLinha());
				if(!tree.add(projetoLinhaPesquisa)){
					lista.addErro("Já existe uma linha de pesquisa/área de concentração para o início da vigência informado.");
				}
			}
		}
		
		return lista;
		
	}
	
	public void validaRemocao(ProjetoPesquisa projeto) throws NegocioException, DAOException {
		if(!ValidatorUtil.isEmpty(tccDao.findByLinhaEProjetoPesquisa(0, projeto.getId())))
			throw new NegocioException("O projeto de pesquisa está associado a trabalho de conclusão");
		else if(!ValidatorUtil.isEmpty(producaoDao.findGeral(null, null, null, null, null, null, null, projeto.getId(), null, null, null, null)))
			throw new NegocioException("O projeto de pesquisa está associado a produção.");
	}
	
	public ListaMensagemNegocio validaRemocaoLinhaPesquisa(long idLinhaPesquisa, long idProjeto) {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(producaoDao.existeProducaoByLinhaEProjetoPesquisa(idLinhaPesquisa, idProjeto)) {
			lista.addErro("A Linha de Pesquisa não pode ser removida, pois possui referência (s) associada (s).");
		}
		
		return lista;
	}

}
